import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NeedService, Need, CreateNeedRequest } from '../service/need.service';
import { BasketService, Basket, BasketItem } from '../service/basket.service';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {
  currentUser: string = '';
  needs: Need[] = [];
  filteredNeeds: Need[] = [];
  basket: Basket = { items: [] };
  searchTerm: string = '';
  newNeedName: string = '';
  newNeedType: string = '';
  newNeedQuantity: number = 1;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private needService: NeedService,
    private basketService: BasketService
  ) {}

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      this.currentUser = params['user'] || '';
      if (this.currentUser) {
        this.loadNeeds();
        this.loadBasket();
      }
    });
  }

  loadNeeds(): void {
    this.needService.getNeeds().subscribe(needs => {
      this.needs = needs;
      this.filterNeeds();
    });
  }

  loadBasket(): void {
    if (this.currentUser) {
      this.basketService.getBasket(this.currentUser).subscribe({
        next: (basket) => {
          console.log('Loaded basket:', basket);
          console.log('Basket items:', basket?.items);
          if (basket?.items) {
            basket.items.forEach((item, index) => {
              console.log(`Item ${index}:`, item);
              console.log(`Item quantityRequested:`, item?.quantityRequested);
              console.log(`Item need:`, item?.need);
            });
          }
          this.basket = basket || { items: [] };
          // Ensure basket has proper structure
          if (!this.basket.items) {
            this.basket.items = [];
          }
        },
        error: (error) => {
          console.log('Error loading basket:', error);
          this.basket = { items: [] };
        }
      });
    }
  }

  filterNeeds(): void {
    if (!this.searchTerm.trim()) {
      this.filteredNeeds = this.needs;
    } else {
      this.filteredNeeds = this.needs.filter(need => 
        need.name.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        need.type.toLowerCase().includes(this.searchTerm.toLowerCase())
      );
    }
  }

  onSearchChange(): void {
    this.filterNeeds();
  }

  isAdmin(): boolean {
    return this.currentUser.toLowerCase() === 'admin';
  }

  logout(): void {
    this.router.navigate(['/login']);
  }

  // Admin functions
  addStock(need: Need): void {
    if (this.isAdmin()) {
      need.quantity += 1;
      this.needService.updateNeed(need).subscribe(() => {
        this.loadNeeds();
      });
    }
  }

  removeStock(need: Need): void {
    if (this.isAdmin() && need.quantity > 0) {
      need.quantity -= 1;
      this.needService.updateNeed(need).subscribe(() => {
        this.loadNeeds();
      });
    }
  }

  addNewNeed(): void {
    if (this.isAdmin() && this.newNeedName && this.newNeedType) {
      const newNeed: CreateNeedRequest = {
        name: this.newNeedName,
        type: this.newNeedType,
        quantity: this.newNeedQuantity
      };
      
      this.needService.createNeed(newNeed).subscribe(() => {
        this.loadNeeds();
        this.clearForm();
      });
    }
  }

  deleteNeed(need: Need): void {
    if (this.isAdmin()) {
      this.needService.deleteNeed(need.id).subscribe(() => {
        this.loadNeeds();
      });
    }
  }

  // Basket functions
  addToBasket(need: Need, quantity: number = 1): void {
    if (need.quantity < quantity) {
      alert(`Only ${need.quantity} items available in stock!`);
      return;
    }

    this.basketService.addItem(this.currentUser, need.id, quantity).subscribe({
      next: (basket) => {
        this.basket = basket;
        alert(`Added ${quantity} ${need.name}(s) to basket`);
      },
      error: (error) => {
        if (error.status === 400) {
          alert(error.error); // Backend validation message
        } else {
          alert('Failed to add item to basket');
        }
      }
    });
  }

  removeFromBasket(needId: number): void {
    this.basketService.removeItem(this.currentUser, needId).subscribe(() => {
      this.loadBasket();
    });
  }

  updateBasketQuantity(needId: number, quantity: number): void {
    console.log('Updating basket quantity:', needId, quantity);
    
    if (isNaN(quantity) || quantity < 0) {
      console.log('Invalid quantity, reloading basket');
      this.loadBasket();
      return;
    }

    if (quantity === 0) {
      this.removeFromBasket(needId);
      return;
    }

    this.basketService.updateQuantity(this.currentUser, needId, quantity).subscribe({
      next: (basket) => {
        console.log('Updated basket:', basket);
        this.basket = basket || { items: [] };
        if (!this.basket.items) {
          this.basket.items = [];
        }
      },
      error: (error) => {
        console.log('Error updating basket:', error);
        if (error.status === 400) {
          alert(error.error);
        } else {
          alert('Failed to update basket quantity');
        }
        this.loadBasket(); // Reload to show correct quantities
      }
    });
  }

  checkout(): void {
    if (this.basket.items.length === 0) return;

    // First, validate that we have enough stock for all items
    const insufficientStock: string[] = [];
    
    for (const basketItem of this.basket.items) {
      const need = this.needs.find(n => n.id === basketItem.need.id);
      if (!need || need.quantity < basketItem.quantityRequested) {
        insufficientStock.push(`${basketItem.need.name} (requested: ${basketItem.quantityRequested}, available: ${need?.quantity || 0})`);
      }
    }

    if (insufficientStock.length > 0) {
      alert(`Insufficient stock for:\n${insufficientStock.join('\n')}\n\nPlease adjust quantities and try again.`);
      return;
    }

    // Process checkout: update stock for each item
    let completedUpdates = 0;
    const totalItems = this.basket.items.length;
    let hasError = false;

    this.basket.items.forEach(basketItem => {
      const need = this.needs.find(n => n.id === basketItem.need.id);
      if (need) {
        // Subtract the requested quantity from the need's stock
        need.quantity -= basketItem.quantityRequested;
        
        // Update the need in the backend
        this.needService.updateNeed(need).subscribe({
          next: () => {
            completedUpdates++;
            // If all updates are complete, clear the basket
            if (completedUpdates === totalItems && !hasError) {
              this.basketService.clearBasket(this.currentUser).subscribe(() => {
                this.basket = { items: [] };
                this.loadNeeds(); // Reload to see updated stock
                alert('Checkout successful!');
              });
            }
          },
          error: (error) => {
            hasError = true;
            console.error('Error updating need:', error);
            alert(`Failed to checkout item: ${need.name}. Please try again.`);
            // Restore the quantity
            need.quantity += basketItem.quantityRequested;
          }
        });
      }
    });
  }

  getBasketTotal(): number {
    if (!this.basket || !this.basket.items) {
      console.log('No basket or items');
      return 0;
    }
    
    console.log('Calculating total for items:', this.basket.items);
    
    const total = this.basket.items.reduce((total, item) => {
      console.log('Processing item:', item);
      const quantity = item && item.quantityRequested ? item.quantityRequested : 0;
      console.log('Item quantityRequested:', quantity);
      return total + quantity;
    }, 0);
    
    console.log('Total calculated:', total);
    return total;
  }

  private clearForm(): void {
    this.newNeedName = '';
    this.newNeedType = '';
    this.newNeedQuantity = 1;
  }
}
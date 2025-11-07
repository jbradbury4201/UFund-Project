import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { tap } from 'rxjs/operators';
import { Need } from './need.service';

export interface BasketItem {
  need: Need;
  quantityRequested: number;
}

export interface Basket {
  items: BasketItem[];
}

@Injectable({
  providedIn: 'root'
})
export class BasketService {
  private apiUrl = 'http://localhost:8080/user';
  
  httpOptions = {
    headers: new HttpHeaders({ 'Content-Type': 'application/json' })
  };

  constructor(private http: HttpClient) { }

  getBasket(username: string): Observable<Basket> {
    return this.http.get<Basket>(`${this.apiUrl}/${username}/basket`).pipe(
      tap(response => console.log('Raw basket response:', response))
    );
  }

  addItem(username: string, needId: number, quantity: number): Observable<Basket> {
    return this.http.post<Basket>(`${this.apiUrl}/${username}/basket/add`, 
      { needId, quantity }, this.httpOptions).pipe(
      tap(response => console.log('Raw add item response:', response))
    );
  }

  removeItem(username: string, needId: number): Observable<Basket> {
    return this.http.delete<Basket>(`${this.apiUrl}/${username}/basket/remove/${needId}`);
  }

  updateQuantity(username: string, needId: number, quantity: number): Observable<Basket> {
    return this.http.put<Basket>(`${this.apiUrl}/${username}/basket/update/${needId}?quantity=${quantity}`, 
      {}, this.httpOptions);
  }

  clearBasket(username: string): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${username}/basket/clear`);
  }
}
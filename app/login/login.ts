import { Component } from '@angular/core';
import { LoginService } from '../service/login-service';
import { User } from '../model/user';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';


@Component({
  selector: 'app-login',
  templateUrl: './login.html',
  standalone: false,
  styleUrls: ['./login.css']
})

export class LoginComponent {
  username = '';
  errorMessage = '';

  constructor(private router: Router) {}

  onLogin() {
    if (!this.username.trim()) {
      this.errorMessage = 'Please enter a username.';
      return;
    }

    // Navigate to dashboard with username as query parameter
    this.router.navigate(['/dashboard'], {
      queryParams: { user: this.username.trim() }
    });
  }
}
// export class LoginComponent {
//   username = '';
//   errorMessage = '';

//   constructor(private LoginService: LoginService) {}

//   onLogin() {
//     this.LoginService.login(this.username).subscribe({
//       next: (user: User) => {
//         console.log('User logged in:', user);
//         // You can redirect or save user data here
//       },
//       error: err => {
//         this.errorMessage = 'Invalid credentials';
//       }
//     });
//   }
// }

import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { User } from '../model/user';

@Injectable({
  providedIn: 'root'
})
export class LoginService {
  private apiUrl = 'http://localhost:3000/users'; // replace with your API endpoint

  constructor(private http: HttpClient) {}

  login(username: string): Observable<User> {
    return this.http.get<User[]>(`${this.apiUrl}?username=${username}`).pipe(
      map(users => {
        if (users.length === 1) {
          const user = users[0];
          // Optionally store in localStorage
          localStorage.setItem('user', JSON.stringify(user));
          return user;
        }
        throw new Error('Invalid credentials');
      }),
      catchError(err => throwError(() => err))
    );
  }

  getCurrentUser(): User | null {
    const userData = localStorage.getItem('user');
    return userData ? JSON.parse(userData) : null;
  }

  logout() {
    localStorage.removeItem('user');
  }
}

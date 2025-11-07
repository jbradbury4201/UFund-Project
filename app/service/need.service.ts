import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Need {
  id: number;
  name: string;
  type: string;
  quantity: number;
}

export interface CreateNeedRequest {
  name: string;
  type: string;
  quantity: number;
}

@Injectable({
  providedIn: 'root'
})
export class NeedService {
  private apiUrl = 'http://localhost:8080/needs';
  
  httpOptions = {
    headers: new HttpHeaders({ 'Content-Type': 'application/json' })
  };

  constructor(private http: HttpClient) { }

  getNeeds(): Observable<Need[]> {
    return this.http.get<Need[]>(this.apiUrl);
  }

  updateNeed(need: Need): Observable<Need> {
    return this.http.put<Need>(this.apiUrl, need, this.httpOptions);
  }

  createNeed(need: CreateNeedRequest): Observable<Need> {
    return this.http.post<Need>(this.apiUrl, need, this.httpOptions);
  }

  deleteNeed(id: number): Observable<Need> {
    return this.http.delete<Need>(`${this.apiUrl}/${id}`);
  }
}
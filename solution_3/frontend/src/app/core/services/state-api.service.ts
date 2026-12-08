import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_PATH } from '../config/api.config';
import { State } from '../models/state.model';

@Injectable({ providedIn: 'root' })
export class StateApiService {
  private readonly http = inject(HttpClient);

  list(): Observable<State[]> {
    return this.http.get<State[]>(`${API_BASE_PATH}/states`);
  }
}

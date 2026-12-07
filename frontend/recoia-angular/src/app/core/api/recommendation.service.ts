import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { HistoryEntry, Recommendation, RecommendationList } from '../models';

@Injectable({ providedIn: 'root' })
export class RecommendationService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/api/recommendations`;

  mine(limit = 12): Observable<RecommendationList> {
    return this.http.get<RecommendationList>(`${this.url}/me`, { params: { limit } });
  }

  history(): Observable<HistoryEntry[]> {
    return this.http.get<HistoryEntry[]>(`${this.url}/me/history`);
  }

  similar(formationId: number): Observable<Recommendation[]> {
    return this.http.get<Recommendation[]>(`${this.url}/similar/${formationId}`);
  }

  refreshAll(): Observable<{ students: number; recommendations: number; failures: number }> {
    return this.http.post<{ students: number; recommendations: number; failures: number }>(
      `${this.url}/admin/refresh`, null);
  }
}

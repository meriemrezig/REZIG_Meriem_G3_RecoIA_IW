import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { map, Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CategoryStat, FormationStat, PlatformStats, Snapshot } from '../models';

export interface DashboardData {
  platformStats: PlatformStats;
  topViewedFormations: FormationStat[];
  topRecommendedFormations: FormationStat[];
  acceptedRecommendations: FormationStat[];
  rejectedRecommendations: FormationStat[];
}

export interface StatisticsData {
  categoryStats: CategoryStat[];
  statsHistory: Snapshot[];
}

const FORMATION_FIELDS = 'formationId title category count';

const DASHBOARD_QUERY = `
  query Dashboard($limit: Int) {
    platformStats {
      totalStudents totalFormations totalConsultations totalFavorites totalRatings averageRating
      totalRecommendations averageRecommendationScore
      acceptedRecommendations rejectedRecommendations acceptanceRate
    }
    topViewedFormations(limit: $limit) { ${FORMATION_FIELDS} }
    topRecommendedFormations(limit: $limit) { ${FORMATION_FIELDS} }
    acceptedRecommendations(limit: $limit) { ${FORMATION_FIELDS} }
    rejectedRecommendations(limit: $limit) { ${FORMATION_FIELDS} }
  }`;

const STATISTICS_QUERY = `
  query Statistics($days: Int) {
    categoryStats { category formations consultations }
    statsHistory(days: $days) {
      capturedAt totalStudents totalConsultations totalFavorites totalRatings
      acceptedRecommendations rejectedRecommendations
    }
  }`;

interface GraphQlResponse<T> {
  data: T | null;
  errors?: { message: string }[];
}

/** Client GraphQL minimal : une requête POST vers analytics-service via la passerelle. */
@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  private readonly http = inject(HttpClient);

  dashboard(limit = 6): Observable<DashboardData> {
    return this.query<DashboardData>(DASHBOARD_QUERY, { limit });
  }

  statistics(days: number): Observable<StatisticsData> {
    return this.query<StatisticsData>(STATISTICS_QUERY, { days });
  }

  captureSnapshot(): Observable<unknown> {
    return this.query('mutation { captureSnapshot { capturedAt } }');
  }

  private query<T>(query: string, variables: object = {}): Observable<T> {
    return this.http
      .post<GraphQlResponse<T>>(`${environment.apiUrl}/api/analytics/graphql`, { query, variables })
      .pipe(
        map((response) => {
          // GraphQL répond 200 même en cas d'erreur : il faut lire le champ « errors »
          if (response.errors?.length || !response.data) {
            throw new Error(response.errors?.[0]?.message ?? 'Réponse GraphQL vide');
          }
          return response.data;
        }),
      );
  }
}

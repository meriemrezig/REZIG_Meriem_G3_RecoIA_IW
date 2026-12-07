import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Category, Formation, FormationFilter, FormationInput, Highlights, ImportReport, Page } from '../models';

@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/api/catalog`;

  highlights(): Observable<Highlights> {
    return this.http.get<Highlights>(`${this.url}/public/highlights`);
  }

  categories(): Observable<Category[]> {
    return this.http.get<Category[]>(`${this.url}/categories`);
  }

  createCategory(name: string): Observable<Category> {
    return this.http.post<Category>(`${this.url}/categories`, { name });
  }

  search(filter: FormationFilter): Observable<Page<Formation>> {
    let params = new HttpParams();
    for (const [key, value] of Object.entries(filter)) {
      // seuls les filtres renseignés sont envoyés
      if (value !== null && value !== '') {
        params = params.set(key, String(value));
      }
    }
    return this.http.get<Page<Formation>>(`${this.url}/formations`, { params });
  }

  get(id: number): Observable<Formation> {
    return this.http.get<Formation>(`${this.url}/formations/${id}`);
  }

  byIds(ids: number[]): Observable<Formation[]> {
    return ids.length
      ? this.http.get<Formation[]>(`${this.url}/formations/by-ids`, { params: { ids: ids.join(',') } })
      : of([]);
  }

  create(formation: FormationInput): Observable<Formation> {
    return this.http.post<Formation>(`${this.url}/formations`, formation);
  }

  update(id: number, formation: FormationInput): Observable<Formation> {
    return this.http.put<Formation>(`${this.url}/formations/${id}`, formation);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/formations/${id}`);
  }

  uploadImage(file: File): Observable<{ url: string }> {
    return this.http.post<{ url: string }>(`${this.url}/images`, fileForm(file));
  }

  importFile(file: File): Observable<ImportReport> {
    return this.http.post<ImportReport>(`${this.url}/import`, fileForm(file));
  }
}

function fileForm(file: File): FormData {
  const data = new FormData();
  data.append('file', file);
  return data;
}

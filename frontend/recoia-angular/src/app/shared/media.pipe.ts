import { Pipe, PipeTransform } from '@angular/core';
import { environment } from '../../environments/environment';

/** Les images envoyées au catalogue sont servies par l'API ; les autres sont locales ou externes. */
@Pipe({ name: 'media' })
export class MediaPipe implements PipeTransform {
  transform(url: string | null | undefined): string {
    if (!url) {
      return '/images/categories/default.svg';
    }
    return url.startsWith('/api/') ? environment.apiUrl + url : url;
  }
}

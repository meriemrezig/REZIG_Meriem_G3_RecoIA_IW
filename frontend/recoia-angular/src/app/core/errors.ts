import { HttpErrorResponse } from '@angular/common/http';

/** Transforme n'importe quelle erreur en message compréhensible. */
export function errorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) {
      return 'Serveur injoignable. Vérifiez que la passerelle (port 8080) est démarrée.';
    }
    const body = error.error as { message?: string; fieldErrors?: Record<string, string> } | null;
    const fields = Object.entries(body?.fieldErrors ?? {}).map(([field, text]) => `${field} : ${text}`);
    if (fields.length) {
      return `${body?.message} (${fields.join(' ; ')})`;
    }
    if (body?.message) {
      return body.message;
    }
    if (error.status === 503 || error.status === 502) {
      return 'Un service est momentanément indisponible. Réessayez dans quelques secondes.';
    }
    return `La requête a échoué (code ${error.status}).`;
  }
  return error instanceof Error ? error.message : 'Une erreur inattendue est survenue.';
}

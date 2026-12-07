import { HttpErrorResponse } from '@angular/common/http';

const AXON_PREFIX = 'An exception was thrown by the remote message handling component: ';

/** Extrait un message lisible d'une erreur renvoyee par le backend (via la Gateway). */
export function errorMessage(err: unknown): string {
  if (err instanceof HttpErrorResponse) {
    if (err.status === 0) {
      return 'Impossible de joindre la Gateway (http://localhost:8889). Les services sont-ils démarrés ?';
    }
    let msg = '';
    if (typeof err.error === 'string') {
      msg = err.error;
    } else if (err.error?.message) {
      msg = err.error.message;
    } else if (err.error?.error) {
      msg = `${err.status} ${err.error.error}`;
    } else {
      msg = err.message;
    }
    return msg.replace(AXON_PREFIX, '');
  }
  return String(err);
}

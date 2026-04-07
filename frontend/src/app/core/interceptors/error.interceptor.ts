import { Injectable } from '@angular/core';
import {
  HttpRequest, HttpHandler, HttpEvent, HttpInterceptor,
  HttpErrorResponse
} from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { AuthService } from '../services/auth.service';

/**
 * Global HTTP error handler:
 *  - 401 → force logout (token expired / invalid)
 *  - 403 → could show a toast; logged here
 *  - others → re-throw so components can handle them
 */
@Injectable()
export class ErrorInterceptor implements HttpInterceptor {

  constructor(private authService: AuthService) {}

  intercept(request: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    return next.handle(request).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 401) {
          this.authService.logout();
        }
        if (error.status === 403) {
          console.warn('Access denied:', request.url);
        }
        // Normalise error message from our ApiResponse wrapper
        const message = error.error?.message ?? error.message ?? 'An unexpected error occurred';
        return throwError(() => new Error(message));
      })
    );
  }
}

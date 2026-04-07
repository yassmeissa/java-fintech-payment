import { Component } from '@angular/core';

@Component({
  selector: 'app-root',
  template: `
    <app-navbar></app-navbar>
    <main class="main-content">
      <router-outlet></router-outlet>
    </main>
  `,
  styles: [`
    .main-content {
      max-width: 1280px;
      margin: 0 auto;
      padding: 1.5rem 1rem;
    }
  `]
})
export class AppComponent {}

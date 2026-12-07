import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <header class="navbar">
      <span class="brand">Ma Banque</span>
      <nav>
        <a routerLink="/beneficiaires" routerLinkActive="active">Beneficiaires</a>
        <a routerLink="/virements" routerLinkActive="active">Virements</a>
        <a routerLink="/assistant" routerLinkActive="active">Assistant</a>
      </nav>
    </header>
    <main class="container">
      <router-outlet />
    </main>
  `,
  styles: [`
    .navbar { display: flex; align-items: center; gap: 32px; padding: 14px 24px; background: #1e3a8a; color: #fff; }
    .brand { font-weight: 700; font-size: 18px; }
    nav { display: flex; gap: 8px; }
    nav a { color: #c7d2fe; text-decoration: none; padding: 6px 12px; border-radius: 6px; }
    nav a.active, nav a:hover { background: rgba(255,255,255,.15); color: #fff; }
  `]
})
export class AppComponent {}

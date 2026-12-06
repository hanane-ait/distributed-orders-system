import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
  <div class="shell">
    <aside class="sidebar">
      <a class="brand" routerLink="/">
        <span class="brand-mark">D</span>
        <span><b>DistribOrder</b><small>MANAGEMENT CONSOLE</small></span>
      </a>
      <div class="nav-label">ESPACE DE TRAVAIL</div>
      <nav>
        <a routerLink="/" routerLinkActive="active" [routerLinkActiveOptions]="{exact:true}"><span>⌂</span>Vue générale</a>
        <a routerLink="/customers" routerLinkActive="active"><span>♙</span>Clients</a>
        <a routerLink="/products" routerLinkActive="active"><span>▦</span>Produits</a>
        <a routerLink="/orders" routerLinkActive="active"><span>⇄</span>Commandes</a>
        <a routerLink="/analytics" routerLinkActive="active"><span>▥</span>Analytics Kafka</a>
      </nav>
      <div class="sidebar-bottom"><span class="status-dot"></span> API Gateway <b>localhost:8080</b></div>
    </aside>
    <main class="main">
      <header class="topbar">
        <div><span class="eyebrow">DISTRIBUTED ORDERS SYSTEM</span><h1>Centre de pilotage</h1></div>
        <div class="top-right"><span class="live-dot"></span> Services connectés <span class="avatar">A</span></div>
      </header>
      <section class="page"><router-outlet /></section>
    </main>
  </div>`
})
export class AppComponent {}
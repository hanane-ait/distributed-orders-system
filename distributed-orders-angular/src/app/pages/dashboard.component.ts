import { Component, OnInit, inject } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService } from '../services/api.service';
import { Customer, Order, Product } from '../models';

@Component({
  standalone: true,
  imports: [RouterLink, DecimalPipe],
  template: `
  <div class="page-heading"><div><span class="eyebrow">APERÇU</span><h2>Vue générale</h2><p>Suivez votre activité commerciale en temps réel.</p></div><a class="btn primary" routerLink="/orders">＋ Nouvelle commande</a></div>
  @if (error) { <div class="alert error">{{error}}</div> }
  <div class="stats-grid">
    <article class="stat-card"><div class="stat-top"><span>Clients</span><span class="stat-icon purple">♙</span></div><strong>{{customers.length}}</strong><small>Clients enregistrés</small></article>
    <article class="stat-card"><div class="stat-top"><span>Produits</span><span class="stat-icon blue">▦</span></div><strong>{{products.length}}</strong><small>Références catalogue</small></article>
    <article class="stat-card"><div class="stat-top"><span>Commandes</span><span class="stat-icon orange">⇄</span></div><strong>{{orders.length}}</strong><small>Commandes enregistrées</small></article>
    <article class="stat-card"><div class="stat-top"><span>Chiffre d'affaires</span><span class="stat-icon green">◆</span></div><strong>{{revenue | number:'1.2-2'}} <i>MAD</i></strong><small>Total des commandes</small></article>
  </div>
  <div class="content-grid">
    <section class="panel"><div class="panel-head"><div><h3>Commandes récentes</h3><p>Dernières commandes du système</p></div><a routerLink="/orders" class="text-link">Tout voir →</a></div>
      @if (orders.length) {
        <div class="table-wrap"><table><thead><tr><th>Référence</th><th>Client</th><th>Statut</th><th>Montant</th></tr></thead><tbody>
        @for (o of orders.slice(0,6); track o.id || o.orderId || $index) {
          <tr><td class="mono">{{o.id || o.orderId || '—'}}</td><td>{{o.customerId}}</td><td><span class="pill">{{o.status || 'CREATED'}}</span></td><td>{{o.totalAmount ?? '—'}}</td></tr>
        }</tbody></table></div>
      } @else { <div class="empty">Aucune commande à afficher.</div> }
    </section>
    <section class="panel quick-panel"><div class="panel-head"><div><h3>Accès rapide</h3><p>Actions fréquentes</p></div></div>
      <a routerLink="/customers" class="quick-link"><span class="quick-icon purple">♙</span><span><b>Gérer les clients</b><small>Consulter et ajouter des clients</small></span><span class="arrow">→</span></a>
      <a routerLink="/products" class="quick-link"><span class="quick-icon blue">▦</span><span><b>Gérer le catalogue</b><small>Produits et disponibilités</small></span><span class="arrow">→</span></a>
      <a routerLink="/analytics" class="quick-link"><span class="quick-icon green">▥</span><span><b>Analytics temps réel</b><small>Fenêtres Kafka de 5 secondes</small></span><span class="arrow">→</span></a>
    </section>
  </div>`
})
export class DashboardComponent implements OnInit {
  private api = inject(ApiService);
  customers: Customer[] = []; products: Product[] = []; orders: Order[] = [];
  error = '';
  get revenue(): number { return this.orders.reduce((s,o) => s + Number(o.totalAmount || 0), 0); }
  ngOnInit(): void {
    forkJoin({c:this.api.customers(), p:this.api.products(), o:this.api.orders()}).subscribe({
      next: r => { this.customers = r.c || []; this.products = r.p || []; this.orders = r.o || []; },
      error: () => this.error = 'Impossible de charger les données. Vérifiez les routes du Gateway et les services.'
    });
  }
}
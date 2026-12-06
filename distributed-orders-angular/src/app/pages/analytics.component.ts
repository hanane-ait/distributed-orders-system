import { Component, OnDestroy, OnInit, inject } from '@angular/core';
import { DecimalPipe } from '@angular/common';
import { ApiService } from '../services/api.service';
import { AnalyticsWindow } from '../models';

@Component({
 standalone:true,imports:[DecimalPipe],
 template:`
 <div class="page-heading"><div><span class="eyebrow">STREAM PROCESSING</span><h2>Analytics Kafka</h2><p>Suivi des commandes agrégées par fenêtres temporelles de 5 secondes.</p></div><div class="refresh-label"><span class="live-dot"></span> Actualisation automatique · 5 s</div></div>
 @if(error){<div class="alert error">{{error}}</div>}
 <div class="stats-grid analytics-stats">
  <article class="stat-card"><div class="stat-top"><span>Commandes (fenêtres visibles)</span><span class="stat-icon purple">⇄</span></div><strong>{{totalOrders}}</strong><small>Somme des compteurs retournés</small></article>
  <article class="stat-card"><div class="stat-top"><span>Montant agrégé</span><span class="stat-icon green">◆</span></div><strong>{{totalAmount | number:'1.2-2'}} <i>MAD</i></strong><small>Somme des montants retournés</small></article>
  <article class="stat-card"><div class="stat-top"><span>Fenêtres reçues</span><span class="stat-icon blue">◷</span></div><strong>{{rows.length}}</strong><small>Résultats présents dans l'API</small></article>
 </div>
 <section class="panel"><div class="panel-head"><div><h3>Résultats par fenêtre</h3><p>Source : GET /analytics/orders</p></div><button class="btn secondary small" (click)="load()">↻ Actualiser</button></div>
 @if(!rows.length){<div class="empty"><div class="empty-icon">▥</div><b>Aucune statistique disponible</b><span>Créez une commande depuis la page Commandes, puis patientez quelques secondes.</span></div>}@else{
 <div class="table-wrap"><table><thead><tr><th>Fenêtre</th><th>Début</th><th>Fin</th><th>Nombre de commandes</th><th>Montant total</th></tr></thead><tbody>
 @for(r of rows;track r.key){<tr><td class="mono">{{r.key}}</td><td>{{r.value.windowStart||'—'}}</td><td>{{r.value.windowEnd||'—'}}</td><td><span class="number-chip">{{r.value.orderCount??0}}</span></td><td><b>{{r.value.totalAmount??0}} MAD</b></td></tr>}
 </tbody></table></div>}
 <div class="panel-footnote">Les fenêtres Kafka sont calculées côté Analytics-Service. Les résultats affichés dépendent des événements effectivement publiés par Order-Service sur le topic <code>orders</code>.</div>
 </section>`
})
export class AnalyticsComponent implements OnInit,OnDestroy{
 private api=inject(ApiService);rows:{key:string;value:AnalyticsWindow}[]=[];error='';private timer?:ReturnType<typeof setInterval>;
 get totalOrders():number{return this.rows.reduce((s,r)=>s+Number(r.value.orderCount||0),0);}
 get totalAmount():number{return this.rows.reduce((s,r)=>s+Number(r.value.totalAmount||0),0);}
 ngOnInit():void{this.load();this.timer=setInterval(()=>this.load(),5000);}
 ngOnDestroy():void{if(this.timer)clearInterval(this.timer);}
 load():void{this.api.analytics().subscribe({next:data=>{this.rows=Object.entries(data||{}).map(([key,value])=>({key,value}));this.error='';},error:()=>this.error='Impossible de joindre Analytics-Service via le Gateway. Vérifiez la route /analytics/**.'});}
}
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../services/api.service';
import { Customer, Order, Product } from '../models';
import { DecimalPipe } from '@angular/common';
@Component({
 standalone:true,imports:[FormsModule, DecimalPipe],
 template:`
 <div class="page-heading"><div><span class="eyebrow">VENTES</span><h2>Commandes</h2><p>Créez, suivez et gérez les commandes clients.</p></div><button class="btn primary" (click)="openForm()">＋ Créer une commande</button></div>
 @if(message){<div class="alert" [class.error]="isError">{{message}}</div>}
 @if(showForm){<section class="panel form-panel"><div class="panel-head"><div><h3>Nouvelle commande</h3><p>Sélectionnez un client et ajoutez les lignes de commande.</p></div><button class="icon-btn" (click)="showForm=false">✕</button></div>
 <form (ngSubmit)="create()"><div class="form-grid">
 <label>Client<select name="customerId" [(ngModel)]="form.customerId" required><option value="">Choisir un client</option>@for(c of customers;track c.id){<option [value]="c.id">{{c.name}} — {{c.id}}</option>}</select></label>
 <label>Adresse de livraison<input name="deliveryAddress" [(ngModel)]="form.deliveryAddress"></label>
 <label>Date de livraison<input name="deliveryDate" type="date" [(ngModel)]="form.deliveryDate"></label>
 </div><div class="line-head"><b>Articles</b><button type="button" class="btn secondary small" (click)="addItem()">＋ Ajouter une ligne</button></div>
 @for(item of items;track $index){<div class="order-line">
 <label>Produit<select [name]="'product'+$index" [(ngModel)]="item.productId" (ngModelChange)="productChanged(item)" required><option value="">Choisir</option>@for(p of products;track p.id||p.productId){<option [value]="p.id||p.productId">{{p.name||p.productName}} — {{p.price??p.unitPrice}} MAD</option>}</select></label>
 <label>Quantité<input [name]="'qty'+$index" type="number" min="1" [(ngModel)]="item.quantity"></label>
 <label>Prix unitaire<input [name]="'price'+$index" type="number" min="0" step="0.01" [(ngModel)]="item.unitPrice"></label>
 <label>Remise (0 à 1)<input [name]="'discount'+$index" type="number" min="0" max="1" step="0.01" [(ngModel)]="item.discount"></label>
 <button type="button" class="icon-btn danger-text remove-line" (click)="removeItem($index)" [disabled]="items.length===1">✕</button>
 </div>}
 <div class="total-preview">Total estimé <strong>{{estimatedTotal | number:'1.2-2'}} MAD</strong></div>
 <div class="form-actions"><button type="button" class="btn secondary" (click)="showForm=false">Annuler</button><button type="submit" class="btn primary" [disabled]="saving">{{saving?'Création…':'Créer la commande'}}</button></div></form></section>}
 <section class="panel"><div class="panel-head"><div><h3>Historique des commandes</h3><p>{{orders.length}} commande(s)</p></div><button class="btn secondary small" (click)="load()">↻ Actualiser</button></div>
 @if(loading){<div class="empty">Chargement…</div>}@else if(!orders.length){<div class="empty">Aucune commande trouvée.</div>}@else{
 <div class="table-wrap"><table><thead><tr><th>Référence</th><th>Client</th><th>Date</th><th>Statut</th><th>Montant</th><th>Actions</th></tr></thead><tbody>
 @for(o of orders;track o.id||o.orderId||$index){<tr><td class="mono">{{o.id||o.orderId||'—'}}</td><td>{{o.customerId}}</td><td>{{o.orderDate||'—'}}</td><td><span class="pill">{{o.status||'CREATED'}}</span></td><td>{{o.totalAmount??'—'}}</td><td><div class="actions"><button class="btn tiny success" (click)="confirm(o)">Confirmer</button><button class="btn tiny danger" (click)="cancel(o)">Annuler</button></div></td></tr>}
 </tbody></table></div>}</section>`
})
export class OrdersComponent implements OnInit{
 private api=inject(ApiService);orders:Order[]=[];customers:Customer[]=[];products:Product[]=[];loading=false;saving=false;showForm=false;message='';isError=false;
 form={customerId:'',deliveryDate:'',deliveryAddress:''};
 items=[{productId:'',productName:'',quantity:1,unitPrice:0,discount:0}];
 get estimatedTotal():number{return this.items.reduce((s,i)=>s+i.quantity*i.unitPrice*(1-i.discount),0);}
 ngOnInit():void{this.load();this.api.customers().subscribe({next:d=>this.customers=d||[],error:()=>{}});this.api.products().subscribe({next:d=>this.products=d||[],error:()=>{}});}
 load():void{this.loading=true;this.api.orders().subscribe({next:d=>{this.orders=d||[];this.loading=false;},error:()=>{this.loading=false;this.fail('Impossible de charger les commandes.');}});}
 openForm():void{this.form={customerId:'',deliveryDate:'',deliveryAddress:''};this.items=[{productId:'',productName:'',quantity:1,unitPrice:0,discount:0}];this.showForm=true;this.message='';}
 addItem():void{this.items.push({productId:'',productName:'',quantity:1,unitPrice:0,discount:0});}
 removeItem(i:number):void{if(this.items.length>1)this.items.splice(i,1);}
 productChanged(item:{productId:string;productName:string;quantity:number;unitPrice:number;discount:number}):void{const p=this.products.find(x=>(x.id||x.productId)===item.productId);if(p){item.productName=p.name||p.productName||'';item.unitPrice=Number(p.price??p.unitPrice??0);}}
 create():void{
  if(!this.form.customerId||this.items.some(i=>!i.productId||i.quantity<1)){this.fail('Choisissez un client et renseignez chaque produit et quantité.');return;}
  this.saving=true;
  const payload = {
   customerId: this.form.customerId,
   deliveryDate: this.form.deliveryDate || undefined,
   deliveryAddress: this.form.deliveryAddress,
   items: this.items.map(i => ({
    productId: i.productId,
    productName: i.productName,
    quantity: Number(i.quantity),
    unitPrice: Number(i.unitPrice),
    discount: Number(i.discount || 0)
   }))
  };
  this.api.createOrder(payload).subscribe({next:()=>{this.saving=false;this.showForm=false;this.message='Commande créée. Consultez Analytics pour voir son impact.';this.isError=false;this.load();},error:()=>{this.saving=false;this.fail('Création refusée. Vérifiez le format attendu par POST /orders et les IDs utilisés.');}});
 }
 confirm(o:Order):void{const id=o.id||o.orderId;if(!id)return;this.api.confirmOrder(id).subscribe({next:()=>{this.message='Commande confirmée.';this.isError=false;this.load();},error:()=>this.fail('Confirmation impossible. Vérifiez PUT /orders/{id}/confirm.')});}
 cancel(o:Order):void{const id=o.id||o.orderId;if(!id)return;this.api.cancelOrder(id).subscribe({next:()=>{this.message='Commande annulée.';this.isError=false;this.load();},error:()=>this.fail('Annulation impossible. Vérifiez PUT /orders/{id}/cancel.')});}
 fail(m:string):void{this.message=m;this.isError=true;}
}
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../services/api.service';
import { Product } from '../models';

@Component({
  standalone:true,imports:[FormsModule],
  template:`
  <div class="page-heading"><div><span class="eyebrow">CATALOGUE</span><h2>Produits</h2><p>Consultez et gérez les produits et les stocks.</p></div><button class="btn primary" (click)="openForm()">＋ Ajouter un produit</button></div>
  @if(message){<div class="alert" [class.error]="isError">{{message}}</div>}
  @if(showForm){<section class="panel form-panel"><div class="panel-head"><div><h3>{{editingId?'Modifier le produit':'Nouveau produit'}}</h3><p>Renseignez les informations du catalogue.</p></div><button class="icon-btn" (click)="showForm=false">✕</button></div>
  <form (ngSubmit)="save()"><div class="form-grid">
    <label>Nom du produit<input name="name" [(ngModel)]="form.name" required></label>
    <label>Catégorie<input name="category" [(ngModel)]="form.category"></label>
    <label>Prix unitaire<input name="price" type="number" min="0" step="0.01" [(ngModel)]="form.price" required></label>
    <label>Quantité en stock<input name="quantity" type="number" min="0" [(ngModel)]="form.quantity"></label>
    <label class="full">Description<textarea name="description" [(ngModel)]="form.description"></textarea></label>
  </div><div class="form-actions"><button type="button" class="btn secondary" (click)="showForm=false">Annuler</button><button type="submit" class="btn primary" [disabled]="saving">{{saving?'Enregistrement…':'Enregistrer'}}</button></div></form></section>}
  <section class="panel"><div class="panel-head"><div><h3>Catalogue produits</h3><p>{{products.length}} produit(s)</p></div><button class="btn secondary small" (click)="load()">↻ Actualiser</button></div>
  @if(loading){<div class="empty">Chargement…</div>}@else if(!products.length){<div class="empty">Aucun produit trouvé.</div>}@else{
  <div class="table-wrap"><table><thead><tr><th>Produit</th><th>Catégorie</th><th>Prix</th><th>Stock</th><th>Statut</th><th>Actions</th></tr></thead><tbody>
  @for(p of products;track p.id||p.productId||$index){<tr><td><b>{{p.name||p.productName||'Produit'}}</b><small class="sub-id">{{p.id||p.productId}}</small></td><td>{{p.category||'—'}}</td><td>{{p.price??p.unitPrice??'—'}} MAD</td><td>{{p.quantity??p.stock??'—'}}</td><td><span class="pill">{{p.status||'ACTIF'}}</span></td><td><div class="actions"><button class="icon-btn" (click)="edit(p)">✎</button><button class="icon-btn danger-text" (click)="remove(p)">⌫</button></div></td></tr>}
  </tbody></table></div>}</section>`
})
export class ProductsComponent implements OnInit{
 private api=inject(ApiService);products:Product[]=[];loading=false;saving=false;showForm=false;editingId='';message='';isError=false;
 form:Product=this.empty();empty():Product{return{name:'',category:'',price:0,quantity:0,description:''};}
 ngOnInit():void{this.load();}
 load():void{this.loading=true;this.api.products().subscribe({next:d=>{this.products=d||[];this.loading=false;},error:()=>{this.loading=false;this.fail('Erreur lors du chargement des produits.');}});}
 openForm():void{this.form=this.empty();this.editingId='';this.showForm=true;this.message='';}
 edit(p:Product):void{this.form={...p,name:p.name||p.productName||'',price:p.price??p.unitPrice??0,quantity:p.quantity??p.stock??0};this.editingId=(p.id||p.productId||'');this.showForm=true;}
 save():void{this.saving=true;const req=this.editingId?this.api.updateProduct(this.editingId,this.form):this.api.createProduct(this.form);req.subscribe({next:()=>{this.saving=false;this.showForm=false;this.message='Produit enregistré.';this.isError=false;this.load();},error:()=>{this.saving=false;this.fail('Enregistrement impossible. Vérifiez les champs attendus par Inventory-Service.');}});}
 remove(p:Product):void{const id=p.id||p.productId;if(!id||!confirm('Supprimer ce produit ?'))return;this.api.deleteProduct(id).subscribe({next:()=>{this.message='Produit supprimé.';this.isError=false;this.load();},error:()=>this.fail('Suppression impossible. Vérifiez DELETE /products/{id}.')});}
 fail(m:string):void{this.message=m;this.isError=true;}
}
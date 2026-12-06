import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from '../services/api.service';
import { Customer } from '../models';

@Component({
  standalone: true, imports: [FormsModule],
  template: `
  <div class="page-heading"><div><span class="eyebrow">GESTION</span><h2>Clients</h2><p>Gérez les informations de vos clients.</p></div><button class="btn primary" (click)="openForm()">＋ Ajouter un client</button></div>
  @if (message) { <div class="alert" [class.error]="isError">{{message}}</div> }
  @if (showForm) {
    <section class="panel form-panel"><div class="panel-head"><div><h3>{{editingId ? 'Modifier le client' : 'Nouveau client'}}</h3><p>Les champs nom et email sont recommandés.</p></div><button class="icon-btn" (click)="showForm=false">✕</button></div>
      <form (ngSubmit)="save()"><div class="form-grid">
        <label>Nom complet<input name="name" [(ngModel)]="form.name" required></label>
        <label>Email<input name="email" type="email" [(ngModel)]="form.email"></label>
        <label>Téléphone<input name="phone" [(ngModel)]="form.phone"></label>
        <label>Adresse<input name="address" [(ngModel)]="form.address"></label>
      </div><div class="form-actions"><button type="button" class="btn secondary" (click)="showForm=false">Annuler</button><button class="btn primary" type="submit" [disabled]="saving">{{saving?'Enregistrement…':'Enregistrer'}}</button></div></form>
    </section>
  }
  <section class="panel"><div class="panel-head"><div><h3>Liste des clients</h3><p>{{customers.length}} client(s)</p></div><button class="btn secondary small" (click)="load()">↻ Actualiser</button></div>
    @if (loading) { <div class="empty">Chargement…</div> } @else if (!customers.length) { <div class="empty">Aucun client trouvé.</div> } @else {
      <div class="table-wrap"><table><thead><tr><th>Nom</th><th>Email</th><th>Téléphone</th><th>Adresse</th><th>Actions</th></tr></thead><tbody>
      @for (c of customers; track c.id || $index) { <tr><td><b>{{c.name}}</b><small class="sub-id">{{c.id}}</small></td><td>{{c.email || '—'}}</td><td>{{c.phone || '—'}}</td><td>{{c.address || '—'}}</td><td><div class="actions"><button class="icon-btn" title="Modifier" (click)="edit(c)">✎</button><button class="icon-btn danger-text" title="Supprimer" (click)="remove(c)">⌫</button></div></td></tr> }
      </tbody></table></div>
    }
  </section>`
})
export class CustomersComponent implements OnInit {
  private api=inject(ApiService); customers:Customer[]=[]; loading=false; saving=false; showForm=false; editingId=''; message=''; isError=false;
  form:Customer=this.empty();
  empty():Customer{return {name:'',email:'',phone:'',address:''};}
  ngOnInit():void{this.load();}
  load():void{this.loading=true;this.api.customers().subscribe({next:d=>{this.customers=d||[];this.loading=false;},error:()=>{this.loading=false;this.fail('Erreur lors du chargement des clients.');}});}
  openForm():void{this.form=this.empty();this.editingId='';this.showForm=true;this.message='';}
  edit(c:Customer):void{this.form={...c};this.editingId=c.id||'';this.showForm=true;this.message='';}
  save():void{this.saving=true;const req=this.editingId?this.api.updateCustomer(this.editingId,this.form):this.api.createCustomer(this.form);req.subscribe({next:()=>{this.saving=false;this.showForm=false;this.message='Client enregistré.';this.isError=false;this.load();},error:()=>{this.saving=false;this.fail('Enregistrement impossible. Vérifiez le endpoint POST/PUT /customers.');}});}
  remove(c:Customer):void{if(!c.id||!confirm(`Supprimer ${c.name} ?`))return;this.api.deleteCustomer(c.id).subscribe({next:()=>{this.message='Client supprimé.';this.isError=false;this.load();},error:()=>this.fail('Suppression impossible. Vérifiez DELETE /customers/{id}.')});}
  fail(m:string):void{this.message=m;this.isError=true;}
}
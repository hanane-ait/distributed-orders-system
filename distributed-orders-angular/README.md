# DistribOrder — Frontend Angular

Frontend Angular standalone pour le projet `distributed-orders-system`.

## Fonctionnalités
- Dashboard : indicateurs clients, produits, commandes et chiffre d'affaires.
- Clients : liste, ajout, modification et suppression.
- Produits : catalogue, ajout, modification et suppression.
- Commandes : création avec plusieurs lignes, confirmation et annulation.
- Analytics : lecture de `GET /analytics/orders` et rafraîchissement automatique toutes les 5 secondes.

## Prérequis
- Node.js 20.11+ (ou version LTS compatible Angular 19)
- npm
- API Gateway démarré sur `http://localhost:8080`

## Installation et démarrage
Depuis le dossier `distributed-orders-frontend` :

```bash
npm install
npm start
```

Puis ouvrir `http://localhost:4200`.

Le fichier `proxy.conf.json` redirige les requêtes `/customers`, `/products`, `/orders` et `/analytics` vers `http://localhost:8080`. Le proxy évite les problèmes CORS pendant le développement.

## Intégration dans le dépôt
Décompresser ce dossier à la racine de `distributed-orders-system` :

```text
distributed-orders-system/
  customer-service/
  inventory-service/
  order-service/
  analytics-service/
  ...
  distributed-orders-frontend/
```

## Contrat API utilisé
Le frontend suppose les routes suivantes sur l'API Gateway :
- `GET/POST /customers`
- `PUT/DELETE /customers/{id}`
- `GET/POST /products`
- `PUT/DELETE /products/{id}`
- `GET/POST /orders`
- `PUT /orders/{id}/confirm`
- `PUT /orders/{id}/cancel`
- `GET /analytics/orders`

Le payload de création de commande envoyé est :
```json
{
  "customerId": "CUSTOMER_ID",
  "deliveryDate": "2026-12-10",
  "deliveryAddress": "Casablanca",
  "items": [
    {
      "productId": "PRODUCT_ID",
      "productName": "Produit",
      "quantity": 2,
      "unitPrice": 100,
      "discount": 0.1
    }
  ]
}
```

**Important :** les noms exacts des champs et routes CRUD peuvent varier selon les contrôleurs déjà présents dans votre backend. Si une action renvoie HTTP 404/400, vérifiez le mapping Spring et adaptez `src/app/services/api.service.ts` ou le payload dans `orders.component.ts`. Le frontend ne modifie pas les microservices.

## Build de production
```bash
npm run build
```

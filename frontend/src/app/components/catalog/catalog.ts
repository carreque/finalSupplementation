import { Component, OnInit, signal } from '@angular/core';
import { Searchbar } from '../searchbar/searchbar';
import { Filter } from '../filter/filter';
import { ProteinService } from '../../services/protein.service';
import { VitaminService } from '../../services/vitamin.service';
import { TrouserService } from '../../services/trouser.service';
import { TshirtService } from '../../services/tshirt.service';
import { HoodieService } from '../../services/hoodie-service';
import { forkJoin } from 'rxjs';
import { ActivatedRoute, RouterLink } from "@angular/router";

@Component({
  selector: 'app-catalog',
  imports: [Searchbar, Filter, RouterLink],
  templateUrl: './catalog.html',
  styleUrl: './catalog.scss',
})
export class Catalog implements OnInit{
  
  private allProducts: catalogProduct[] = [];
  public catalogProducts = signal<catalogProduct[]>([]);

  constructor(
    private proteinService: ProteinService,
    private vitaminService: VitaminService,
    private trouserService: TrouserService,
    private tshirtService: TshirtService,
    private hoodieService: HoodieService,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.getProducts();
    this.route.queryParams.subscribe(params => {
      this.currentType = params['type'] || '';
      this.applyAll();
    });
  }
  private getProducts (){
      forkJoin({
        proteins : this.proteinService.getAllProteins(),
        vitamins: this.vitaminService.getVitamins(),
        trousers: this.trouserService.getTrousers(),
        hoodies: this.hoodieService.getHoodies(),
        tshirts: this.tshirtService.getTShirts()
      }).subscribe({
        next: (data) => {
          console.log('DATA OK:', data);
          this.allProducts = [
            ...data.proteins.map(p => ({...p, type: 'protein'})),
            ...data.vitamins.map(v => ({ ...v, type: 'vitamin' })),
            ...data.trousers.map(t => ({ ...t, type: 'trouser', isVegan: false, isNational: false })),
            ...data.hoodies.map(h => ({ ...h, type: 'hoodie', isVegan: false, isNational: false })),
            ...data.tshirts.map(ts => ({ ...ts, type: 'tshirt', isVegan: false, isNational: false }))
          ];
          this.applyAll();
        },
        error: (error) => {
          console.log(error);
        }
      });
  }

  getImage(product: catalogProduct): string {
    switch (product.type) {
      case 'tshirt':
        return 'assets/tshirt/TShirtPrincipal.png';
      case 'hoodie':
        return 'assets/hoodie/hoodiePrincipal.png';
      case 'trouser':
        return 'assets/trouser/trouserPrincipal.png';
      case 'protein': {
        const folder = product.isIsolate ? 'proteinISO' : 'proteinWhey';
        return `assets/${folder}/${folder}Principal.png`;
      }
      case 'vitamin':
        return 'assets/vitamin/vitaminPrincipal.png';
      default:
        return 'assets/tshirt.png';
    }
  }

  getFullStars(value: number): number{
    return Math.floor(value);
  }

  hasHalfStar(value: number): boolean {
    return value % 1 >= 0.5;
  }

  getRating(value: any): number {
    const rating = Number(value);
    return isNaN(rating) ? 0 : Math.min(Math.max(rating, 0), 5);
  }

  private currentType: string = '';
  private currentFilters: any = {};
  private currentSearch: string = '';

  searchProducts(term: any): void {
    this.currentSearch = term.toLowerCase();
    this.applyAll();
  }

  applyFilters(filters: any): void {
    this.currentFilters = filters;
    this.applyAll();
  }

  private applyAll(): void {
    let filtered = [...this.allProducts];

    if (this.currentType) {
      filtered = this.filterByType(filtered, this.currentType);
    }

    if (this.currentSearch) {
      filtered = filtered.filter(p => p.name.toLowerCase().includes(this.currentSearch));
    }

    if (this.currentFilters.minPrice != null) {
      filtered = filtered.filter(p => p.price >= this.currentFilters.minPrice);
    }

    if (this.currentFilters.maxPrice != null) {
      filtered = filtered.filter(p => p.price <= this.currentFilters.maxPrice);
    }

    if (this.currentFilters.vegan) {
      filtered = filtered.filter(p => p.isVegan);
    }

    if (this.currentFilters.international) {
      filtered = filtered.filter(p => !p.isNational);
    }

    this.catalogProducts.set(filtered);
  }

  private filterByType(products: catalogProduct[], type: string): catalogProduct[] {
    switch (type) {
      case 'protein-whey':
        return products.filter(p => p.type === 'protein' && p.name.toLowerCase().includes('whey'));
      case 'protein-isolate':
        return products.filter(p => p.type === 'protein' && p.name.toLowerCase().includes('isolate'));
      case 'vitamin':
      case 'creatine':
      case 'workout':
      case 'hoodie':
      case 'tshirt':
      case 'trouser':
        return products.filter(p => p.type === type);
      default:
        return products;
    }
  }
}

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Catalog } from './catalog';
import { ProteinService } from '../../services/protein.service';
import { VitaminService } from '../../services/vitamin.service';
import { TrouserService } from '../../services/trouser.service';
import { TshirtService } from '../../services/tshirt.service';
import { HoodieService } from '../../services/hoodie-service';
import { of } from 'rxjs';
import { provideRouter } from '@angular/router';
import {
  mockCatalogProteins,
  mockCatalogVitamins,
  mockCatalogTrousers,
  mockCatalogHoodies,
  mockCatalogTshirts,
} from '../../mock/mock-data';

describe('Catalog', () => {
  let component: Catalog;
  let fixture: ComponentFixture<Catalog>;

  const proteins = mockCatalogProteins;
  const vitamins = mockCatalogVitamins;
  const trousers = mockCatalogTrousers;
  const hoodies  = mockCatalogHoodies;
  const tshirts  = mockCatalogTshirts;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Catalog],
      providers: [
        provideRouter([]),
        { provide: ProteinService,  useValue: { getAllProteins: () => of(proteins) } },
        { provide: VitaminService,  useValue: { getVitamins:   () => of(vitamins) } },
        { provide: TrouserService,  useValue: { getTrousers:   () => of(trousers) } },
        { provide: HoodieService,   useValue: { getHoodies:    () => of(hoodies)  } },
        { provide: TshirtService,   useValue: { getTShirts:    () => of(tshirts)  } },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Catalog);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  });

  // --- init ---

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load all products from all services on init', () => {
    const total = proteins.length + vitamins.length + trousers.length + hoodies.length + tshirts.length;
    expect(component.catalogProducts().length).toBe(total);
  });

  // --- search ---

  it('should filter products by name (case-insensitive)', () => {
    component.searchProducts('whey');
    expect(component.catalogProducts().every(p => p.name.toLowerCase().includes('whey'))).toBe(true);
  });

  it('should restore the full list when search term is cleared', () => {
    const total = component.catalogProducts().length;
    component.searchProducts('whey');
    component.searchProducts('');
    expect(component.catalogProducts().length).toBe(total);
  });

  // --- price filters ---

  it('should exclude products below minPrice', () => {
    component.applyFilters({ minPrice: 25 });
    expect(component.catalogProducts().every(p => p.price >= 25)).toBe(true);
  });

  it('should exclude products above maxPrice', () => {
    component.applyFilters({ maxPrice: 30 });
    expect(component.catalogProducts().every(p => p.price <= 30)).toBe(true);
  });

  // --- boolean filters ---

  it('should keep only vegan products when vegan filter is active', () => {
    component.applyFilters({ vegan: true });
    expect(component.catalogProducts().every(p => p.isVegan)).toBe(true);
  });

  it('should keep only international products when international filter is active', () => {
    component.applyFilters({ international: true });
    expect(component.catalogProducts().every(p => !p.isNational)).toBe(true);
  });

  // --- composition ---

  it('should apply search and price filter together', () => {
    component.searchProducts('protein');
    component.applyFilters({ maxPrice: 35 });
    const results = component.catalogProducts();
    expect(results.every(p => p.name.toLowerCase().includes('protein'))).toBe(true);
    expect(results.every(p => p.price <= 35)).toBe(true);
  });

  // --- helper methods ---

  it('getFullStars should return the floor of the value', () => {
    expect(component.getFullStars(4.7)).toBe(4);
    expect(component.getFullStars(3.0)).toBe(3);
  });

  it('hasHalfStar should return true when decimal part is >= 0.5', () => {
    expect(component.hasHalfStar(4.5)).toBe(true);
    expect(component.hasHalfStar(4.0)).toBe(false);
    expect(component.hasHalfStar(3.4)).toBe(false);
  });

  it('getRating should clamp values between 0 and 5', () => {
    expect(component.getRating(-1)).toBe(0);
    expect(component.getRating(6)).toBe(5);
    expect(component.getRating(3)).toBe(3);
  });

  it('getRating should return 0 for non-numeric values', () => {
    expect(component.getRating('abc')).toBe(0);
    expect(component.getRating(null)).toBe(0);
  });

  // --- product image ---

  it('getImage should return the principal asset for each product type', () => {
    expect(component.getImage({ type: 'tshirt' } as any)).toBe('assets/tshirt/TShirtPrincipal.png');
    expect(component.getImage({ type: 'hoodie' } as any)).toBe('assets/hoodie/hoodiePrincipal.png');
    expect(component.getImage({ type: 'trouser' } as any)).toBe('assets/trouser/trouserPrincipal.png');
    expect(component.getImage({ type: 'vitamin' } as any)).toBe('assets/vitamin/vitaminPrincipal.png');
  });

  it('getImage should pick whey vs ISO protein based on isIsolate', () => {
    expect(component.getImage({ type: 'protein', isIsolate: false } as any))
      .toBe('assets/proteinWhey/proteinWheyPrincipal.png');
    expect(component.getImage({ type: 'protein', isIsolate: true } as any))
      .toBe('assets/proteinISO/proteinISOPrincipal.png');
  });

  it('getImage should fall back when the type is unknown', () => {
    expect(component.getImage({ type: 'mystery' } as any)).toBe('assets/tshirt.png');
  });

  it('should render each card with its type-specific image', () => {
    const imgs = Array.from(
      fixture.nativeElement.querySelectorAll('.card-img-top')
    ) as HTMLImageElement[];
    const srcs = imgs.map(i => i.getAttribute('src'));

    expect(srcs).toContain('assets/hoodie/hoodiePrincipal.png');
    expect(srcs).toContain('assets/trouser/trouserPrincipal.png');
    expect(srcs).toContain('assets/tshirt/TShirtPrincipal.png');
    expect(srcs).toContain('assets/vitamin/vitaminPrincipal.png');
    expect(srcs.every(s => s === 'assets/proteinWhey/proteinWheyPrincipal.png')).toBe(false);
  });

  // --- DOM ---

  it('should show "No hay productos" when the filtered list is empty', () => {
    component.searchProducts('xxxxxxxxxxxxxxxxxxx');
    fixture.detectChanges();
    const allP = Array.from(fixture.nativeElement.querySelectorAll('p')) as HTMLElement[];
    const msg = allP.find(p => p.textContent?.trim() === 'No hay productos');
    expect(msg).toBeTruthy();
  });
});

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { BehaviorSubject, of } from 'rxjs';
import { ActivatedRoute } from '@angular/router';
import { ProductDetail } from './product-detail';
import { ProductDetailService } from '../../services/product-detail.service';
import { FeedbackService } from '../../services/feedback.service';
import {
  mockDetailProduct,
  mockHoodieResponse,
  mockTrouserResponse,
  mockTshirtResponse,
  mockVitaminResponse,
  mockProteinResponse,
} from '../../mock/mock-data';

describe('ProductDetail', () => {
  let component: ProductDetail;
  let fixture: ComponentFixture<ProductDetail>;
  let paramsMock: BehaviorSubject<any>;
  let queryParamsMock: BehaviorSubject<any>;
  let productMock: any;

  async function setup(type: string, product: any) {
    TestBed.resetTestingModule();
    paramsMock = new BehaviorSubject<any>({ id: product.id });
    queryParamsMock = new BehaviorSubject<any>({ type });
    productMock = product;

    await TestBed.configureTestingModule({
      imports: [ProductDetail],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: {
            params: paramsMock.asObservable(),
            queryParams: queryParamsMock.asObservable(),
          },
        },
        {
          provide: ProductDetailService,
          useValue: { getProduct: () => of(productMock) },
        },
        {
          provide: FeedbackService,
          useValue: {
            getByItem: () => of([]),
            save: () => of(void 0),
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(ProductDetail);
    component = fixture.componentInstance;
    fixture.detectChanges();
    await fixture.whenStable();
  }

  beforeEach(async () => {
    await setup('protein', mockDetailProduct);
  });

  // --- creation & data loading ---

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display the product name', () => {
    const h2: HTMLElement = fixture.nativeElement.querySelector('h2');
    expect(h2?.textContent?.trim()).toContain('Test Protein');
  });

  it('should display the product price', () => {
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('30 €');
  });

  it('should display the product description', () => {
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('A great protein shake');
  });

  it('should set loading to false after product loads', () => {
    expect(component.loading()).toBe(false);
  });

  // --- tabs ---

  it('should default activeTab to "description"', () => {
    expect(component.activeTab).toBe('description');
  });

  it('should set activeTab to "features" when its tab button is clicked', () => {
    const buttons: NodeListOf<HTMLButtonElement> = fixture.nativeElement.querySelectorAll('.nav-link');
    const featuresBtn = Array.from(buttons).find(b => b.textContent?.includes('Características'));
    featuresBtn?.click();
    expect(component.activeTab).toBe('features');
  });

  it('should set activeTab to "reviews" when its tab button is clicked', () => {
    const buttons: NodeListOf<HTMLButtonElement> = fixture.nativeElement.querySelectorAll('.nav-link');
    const reviewsBtn = Array.from(buttons).find(b => b.textContent?.includes('Opiniones'));
    reviewsBtn?.click();
    expect(component.activeTab).toBe('reviews');
  });

  it('should not render a "Relacionados" tab button', () => {
    const buttons: NodeListOf<HTMLButtonElement> = fixture.nativeElement.querySelectorAll('.nav-link');
    const relatedBtn = Array.from(buttons).find(b => b.textContent?.includes('Relacionados'));
    expect(relatedBtn).toBeUndefined();
  });

  it('should only render the active tab content', () => {
    const buttons: NodeListOf<HTMLButtonElement> = fixture.nativeElement.querySelectorAll('.nav-link');
    const featuresBtn = Array.from(buttons).find(b => b.textContent?.includes('Características')) as HTMLButtonElement;
    featuresBtn.click();
    fixture.detectChanges();

    const content: HTMLElement = fixture.nativeElement.querySelector('.border.border-top-0');
    expect(content.textContent).toContain('No hay características disponibles.');
    expect(content.textContent).not.toContain('A great protein shake');
  });

  it('should mark the active tab button with the "active" CSS class', () => {
    const buttons: NodeListOf<HTMLButtonElement> = fixture.nativeElement.querySelectorAll('.nav-link');
    const reviewsBtn = Array.from(buttons).find(b => b.textContent?.includes('Opiniones')) as HTMLButtonElement;
    reviewsBtn.click();
    fixture.detectChanges();

    expect(reviewsBtn.classList).toContain('active');
  });

  // --- image gallery ---

  describe('image gallery', () => {
    it('uses tshirt assets when productType is tshirt', async () => {
      await setup('tshirt', mockTshirtResponse);
      const main: HTMLImageElement = fixture.nativeElement.querySelector('.bg-light img');
      const thumbs: NodeListOf<HTMLImageElement> =
        fixture.nativeElement.querySelectorAll('.img-thumbnail');

      expect(main.getAttribute('src')).toBe('assets/tshirt/TShirtPrincipal.png');
      expect(thumbs.length).toBe(4);
      expect(thumbs[1].getAttribute('src')).toBe('assets/tshirt/blackSecondary.png');
      expect(thumbs[2].getAttribute('src')).toBe('assets/tshirt/blueTShirt.png');
      expect(thumbs[3].getAttribute('src')).toBe('assets/tshirt/greenTShirt.png');
    });

    it('uses hoodie assets when productType is hoodie', async () => {
      await setup('hoodie', mockHoodieResponse);
      const main: HTMLImageElement = fixture.nativeElement.querySelector('.bg-light img');
      const thumbs = fixture.nativeElement.querySelectorAll('.img-thumbnail');

      expect(main.getAttribute('src')).toBe('assets/hoodie/hoodiePrincipal.png');
      expect(thumbs.length).toBe(3);
    });

    it('uses trouser assets when productType is trouser', async () => {
      await setup('trouser', mockTrouserResponse);
      const main: HTMLImageElement = fixture.nativeElement.querySelector('.bg-light img');
      const thumbs = fixture.nativeElement.querySelectorAll('.img-thumbnail');

      expect(main.getAttribute('src')).toBe('assets/trouser/trouserPrincipal.png');
      expect(thumbs.length).toBe(3);
    });

    it('uses proteinWhey assets when isIsolate is false', async () => {
      await setup('protein', { ...mockProteinResponse, isIsolate: false });
      const main: HTMLImageElement = fixture.nativeElement.querySelector('.bg-light img');
      expect(main.getAttribute('src')).toBe('assets/proteinWhey/proteinWheyPrincipal.png');
    });

    it('uses proteinISO assets when isIsolate is true', async () => {
      await setup('protein', { ...mockProteinResponse, isIsolate: true });
      const main: HTMLImageElement = fixture.nativeElement.querySelector('.bg-light img');
      expect(main.getAttribute('src')).toBe('assets/proteinISO/proteinISOPrincipal.png');
    });

    it('uses vitamin assets when productType is vitamin', async () => {
      await setup('vitamin', mockVitaminResponse);
      const main: HTMLImageElement = fixture.nativeElement.querySelector('.bg-light img');
      const thumbs = fixture.nativeElement.querySelectorAll('.img-thumbnail');

      expect(main.getAttribute('src')).toBe('assets/vitamin/vitaminPrincipal.png');
      expect(thumbs.length).toBe(3);
    });

    it('swaps the main image when a thumbnail is clicked', async () => {
      await setup('tshirt', mockTshirtResponse);
      const thumbs: NodeListOf<HTMLImageElement> =
        fixture.nativeElement.querySelectorAll('.img-thumbnail');
      thumbs[2].click();
      fixture.detectChanges();

      const main: HTMLImageElement = fixture.nativeElement.querySelector('.bg-light img');
      expect(main.getAttribute('src')).toBe('assets/tshirt/blueTShirt.png');
    });
  });
});

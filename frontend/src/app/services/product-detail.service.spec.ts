import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ProductDetailService } from './product-detail.service';
import { ProteinService } from './protein.service';
import { VitaminService } from './vitamin.service';
import { HoodieService } from './hoodie-service';
import { TrouserService } from './trouser.service';
import { TshirtService } from './tshirt.service';
import { mockProductDetailResult } from '../mock/mock-data';

const ID = 'uuid-1';

describe('ProductDetailService', () => {
  let service: ProductDetailService;

  let proteinSpy: { getById: ReturnType<typeof vi.fn> };
  let vitaminSpy: { getById: ReturnType<typeof vi.fn> };
  let hoodieSpy: { getById: ReturnType<typeof vi.fn> };
  let trouserSpy: { getById: ReturnType<typeof vi.fn> };
  let tshirtSpy: { getById: ReturnType<typeof vi.fn> };

  beforeEach(() => {
    proteinSpy  = { getById: vi.fn().mockReturnValue(of(mockProductDetailResult)) };
    vitaminSpy  = { getById: vi.fn().mockReturnValue(of(mockProductDetailResult)) };
    hoodieSpy   = { getById: vi.fn().mockReturnValue(of(mockProductDetailResult)) };
    trouserSpy  = { getById: vi.fn().mockReturnValue(of(mockProductDetailResult)) };
    tshirtSpy   = { getById: vi.fn().mockReturnValue(of(mockProductDetailResult)) };

    TestBed.configureTestingModule({
      providers: [
        ProductDetailService,
        { provide: ProteinService,  useValue: proteinSpy  },
        { provide: VitaminService,  useValue: vitaminSpy  },
        { provide: HoodieService,   useValue: hoodieSpy   },
        { provide: TrouserService,  useValue: trouserSpy  },
        { provide: TshirtService,   useValue: tshirtSpy   },
      ],
    });
    service = TestBed.inject(ProductDetailService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should delegate to ProteinService for type "protein"', () => {
    service.getProduct('protein', ID).subscribe();
    expect(proteinSpy.getById).toHaveBeenCalledWith(ID);
  });

  it('should delegate to VitaminService for type "vitamin"', () => {
    service.getProduct('vitamin', ID).subscribe();
    expect(vitaminSpy.getById).toHaveBeenCalledWith(ID);
  });

  it('should delegate to HoodieService for type "hoodie"', () => {
    service.getProduct('hoodie', ID).subscribe();
    expect(hoodieSpy.getById).toHaveBeenCalledWith(ID);
  });

  it('should delegate to TrouserService for type "trouser"', () => {
    service.getProduct('trouser', ID).subscribe();
    expect(trouserSpy.getById).toHaveBeenCalledWith(ID);
  });

  it('should delegate to TshirtService for type "tshirt"', () => {
    service.getProduct('tshirt', ID).subscribe();
    expect(tshirtSpy.getById).toHaveBeenCalledWith(ID);
  });

  it('should return the product data from the delegated service', () => {
    let result: any;
    service.getProduct('protein', ID).subscribe(data => (result = data));
    expect(result).toEqual(mockProductDetailResult);
  });

  it('should emit an error for an unknown type', () => {
    let errorMsg = '';
    service.getProduct('unknown', ID).subscribe({
      error: (err: Error) => (errorMsg = err.message),
    });
    expect(errorMsg).toContain('Unknown product type');
  });
});

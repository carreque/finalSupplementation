import { Injectable } from '@angular/core';
import { Observable, throwError } from 'rxjs';
import { ProteinService } from './protein.service';
import { VitaminService } from './vitamin.service';
import { HoodieService } from './hoodie-service';
import { TrouserService } from './trouser.service';
import { TshirtService } from './tshirt.service';

@Injectable({
  providedIn: 'root',
})
export class ProductDetailService {
  constructor(
    private proteinService: ProteinService,
    private vitaminService: VitaminService,
    private hoodieService: HoodieService,
    private trouserService: TrouserService,
    private tshirtService: TshirtService
  ) {}

  getProduct(type: string, id: string): Observable<any> {
    switch (type) {
      case 'protein':
        return this.proteinService.getById(id);
      case 'vitamin':
        return this.vitaminService.getById(id);
      case 'hoodie':
        return this.hoodieService.getById(id);
      case 'trouser':
        return this.trouserService.getById(id);
      case 'tshirt':
        return this.tshirtService.getById(id);
      default:
        return throwError(() => new Error(`Unknown product type: ${type}`));
    }
  }
}

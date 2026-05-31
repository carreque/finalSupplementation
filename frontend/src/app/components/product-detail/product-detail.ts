import { Component, OnInit, computed, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { combineLatest } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { CommonModule } from '@angular/common';
import { ProductDetailService } from '../../services/product-detail.service';
import { CartService } from '../../services/cart.service';
import { FeedbackService } from '../../services/feedback.service';
import { FeedbackRequest, FeedbackResponse } from '../../models/feedback';

type ImageSet = { main: string; thumbnails: string[] };

const FALLBACK: ImageSet = { main: 'assets/tshirt.png', thumbnails: [] };

@Component({
  selector: 'app-product-detail',
  imports: [ReactiveFormsModule, CommonModule],
  templateUrl: './product-detail.html',
  styleUrl: './product-detail.scss',
})
export class ProductDetail implements OnInit {
  product = signal<any>(null);
  productType = signal<string>('');
  productId = signal<string>('');
  loading = signal(true);
  error = signal(false);
  activeTab = 'description';
  selectedSize = signal<string>('');
  quantity = signal<number>(1);

  selectedImage = signal<string>('');

  images = computed<ImageSet>(() => {
    const type = this.productType();
    const p = this.product();
    if (!p) return FALLBACK;

    switch (type) {
      case 'tshirt':
        return {
          main: 'assets/tshirt/TShirtPrincipal.png',
          thumbnails: [
            'assets/tshirt/TShirtPrincipal.png',
            'assets/tshirt/blackSecondary.png',
            'assets/tshirt/blueTShirt.png',
            'assets/tshirt/greenTShirt.png',
          ],
        };
      case 'hoodie':
        return {
          main: 'assets/hoodie/hoodiePrincipal.png',
          thumbnails: [
            'assets/hoodie/hoodiePrincipal.png',
            'assets/hoodie/hoodieBlack.png',
            'assets/hoodie/hoodieGrey.png',
          ],
        };
      case 'trouser':
        return {
          main: 'assets/trouser/trouserPrincipal.png',
          thumbnails: [
            'assets/trouser/trouserPrincipal.png',
            'assets/trouser/trouserBlack.png',
            'assets/trouser/trouserBlue.png',
          ],
        };
      case 'protein': {
        const folder = p.isIsolate ? 'proteinISO' : 'proteinWhey';
        return {
          main: `assets/${folder}/${folder}Principal.png`,
          thumbnails: [
            `assets/${folder}/${folder}Principal.png`,
            `assets/${folder}/${folder}Vanilla.png`,
            `assets/${folder}/${folder}Chocolate.png`,
          ],
        };
      }
      case 'vitamin':
        return {
          main: 'assets/vitamin/vitaminPrincipal.png',
          thumbnails: [
            'assets/vitamin/vitaminPrincipal.png',
            'assets/vitamin/vitaminSecondary.png',
            'assets/vitamin/vitaminThird.png'
          ],
        };
      default:
        return FALLBACK;
    }
  });

  mainImage = computed<string>(() => this.selectedImage() || this.images().main);

  feedback = signal<FeedbackResponse[]>([]);

  feedbackForm: FormGroup;

  constructor(
    private route: ActivatedRoute,
    private productDetailService: ProductDetailService,
    private cartService: CartService,
    private feedbackService: FeedbackService,
    private fb: FormBuilder
  ) {
    this.feedbackForm = this.fb.group({
      name: ['', [Validators.required, Validators.minLength(2)]],
      rating: [5, [Validators.required, Validators.min(1), Validators.max(5)]],
      text: ['', [Validators.required, Validators.minLength(3)]],
    });
  }

  ngOnInit(): void {
    combineLatest([this.route.params, this.route.queryParams])
      .pipe(
        switchMap(([params, queryParams]) => {
          const id: string = params['id'];
          const type: string = queryParams['type'] ?? '';
          this.productType.set(type);
          this.productId.set(id);
          this.loading.set(true);
          this.error.set(false);
          this.loadFeedback();
          return this.productDetailService.getProduct(type, id);
        })
      )
      .subscribe({
        next: (data) => {
          this.product.set(data);
          this.selectedImage.set('');
          this.loading.set(false);
        },
        error: (err) => {
          console.error(err);
          this.error.set(true);
          this.loading.set(false);
        },
      });
  }

  selectImage(src: string): void {
    this.selectedImage.set(src);
  }

  isSuplement(): boolean {
    return this.productType() === 'protein' || this.productType() === 'vitamin';
  }

  isClothes(): boolean {
    return ['hoodie', 'tshirt', 'trouser'].includes(this.productType());
  }

  getFullStars(value: number): number {
    return Math.floor(value);
  }

  hasHalfStar(value: number): boolean {
    return value % 1 >= 0.5;
  }

  addToCart(): void {
    this.cartService
      .addItem(
        this.product(),
        this.productType(),
        this.quantity(),
        this.selectedSize() || undefined
      )
      .subscribe();
  }

  private loadFeedback(): void {
    this.feedbackService.getByItem(this.productId()).subscribe({
      next: (list) => this.feedback.set(this.sortByCreatedDesc(list ?? [])),
      error: (err) => {
        console.error('Failed to load feedback', err);
        this.feedback.set([]);
      },
    });
  }

  private loadProduct(): void {
    this.productDetailService.getProduct(this.productType(), this.productId()).subscribe({
      next: (data) => this.product.set(data),
      error: (err) => console.error('Failed to refresh product', err),
    });
  }

  private sortByCreatedDesc(list: FeedbackResponse[]): FeedbackResponse[] {
    return [...list].sort((a, b) => b.createdAt.localeCompare(a.createdAt));
  }

  submitFeedback(): void {
    if (this.feedbackForm.invalid) {
      this.feedbackForm.markAllAsTouched();
      return;
    }
    const { name, rating, text } = this.feedbackForm.value;
    const payload: FeedbackRequest = { name, comment: text, review: rating };

    this.feedbackService.save(this.productId(), payload).subscribe({
      next: () => {
        this.feedbackForm.reset({ name: '', rating: 5, text: '' });
        this.loadFeedback();
        this.loadProduct();
      },
      error: (err) => console.error('Failed to save feedback', err),
    });
  }
}

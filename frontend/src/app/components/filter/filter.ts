import { Component, EventEmitter, Output } from '@angular/core';
import { CatalogFilters } from '../../models/catalogFilter';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-filter',
  imports: [FormsModule],
  templateUrl: './filter.html',
  styleUrl: './filter.scss',
})
export class Filter {
  @Output() filtersChange = new EventEmitter<CatalogFilters>();

  minPrice?: number;
  maxPrice?: number;
  vegan: boolean = false;
  international: boolean = false;

  applyFilters() {
    this.filtersChange.emit({
      minPrice: this.minPrice,
      maxPrice: this.maxPrice,
      vegan: this.vegan,
      international: this.international
    });
  }
}

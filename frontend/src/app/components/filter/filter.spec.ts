import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Filter } from './filter';
import { CatalogFilters } from '../../models/catalogFilter';

describe('Filter', () => {
  let component: Filter;
  let fixture: ComponentFixture<Filter>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Filter],
    }).compileComponents();

    fixture = TestBed.createComponent(Filter);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should emit default values when nothing is set', () => {
    let emitted: CatalogFilters | undefined;
    component.filtersChange.subscribe((f: CatalogFilters) => (emitted = f));

    component.applyFilters();

    expect(emitted).toEqual({
      minPrice: undefined,
      maxPrice: undefined,
      vegan: false,
      international: false,
    });
  });

  it('should emit the minPrice when set', () => {
    let emitted: CatalogFilters | undefined;
    component.filtersChange.subscribe((f: CatalogFilters) => (emitted = f));

    component.minPrice = 10;
    component.applyFilters();

    expect(emitted?.minPrice).toBe(10);
  });

  it('should emit the maxPrice when set', () => {
    let emitted: CatalogFilters | undefined;
    component.filtersChange.subscribe((f: CatalogFilters) => (emitted = f));

    component.maxPrice = 50;
    component.applyFilters();

    expect(emitted?.maxPrice).toBe(50);
  });

  it('should emit vegan: true when the vegan checkbox is toggled', () => {
    let emitted: CatalogFilters | undefined;
    component.filtersChange.subscribe((f: CatalogFilters) => (emitted = f));

    component.vegan = true;
    component.applyFilters();

    expect(emitted?.vegan).toBe(true);
  });

  it('should emit international: true when the international checkbox is toggled', () => {
    let emitted: CatalogFilters | undefined;
    component.filtersChange.subscribe((f: CatalogFilters) => (emitted = f));

    component.international = true;
    component.applyFilters();

    expect(emitted?.international).toBe(true);
  });

  it('should emit when the Apply Filter button is clicked', () => {
    const spy = vi.spyOn(component.filtersChange, 'emit');

    const button: HTMLButtonElement = fixture.nativeElement.querySelector('button');
    button.click();

    expect(spy).toHaveBeenCalledTimes(1);
  });
});

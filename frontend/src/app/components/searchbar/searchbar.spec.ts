import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Searchbar } from './searchbar';

describe('Searchbar', () => {
  let component: Searchbar;
  let fixture: ComponentFixture<Searchbar>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Searchbar],
    }).compileComponents();

    fixture = TestBed.createComponent(Searchbar);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should emit the typed value on input', () => {
    const emitted: string[] = [];
    component.searchChange.subscribe((v: string) => emitted.push(v));

    const input: HTMLInputElement = fixture.nativeElement.querySelector('input');
    input.value = 'whey';
    input.dispatchEvent(new Event('input'));

    expect(emitted).toEqual(['whey']);
  });

  it('should emit an empty string when the input is cleared', () => {
    const emitted: string[] = [];
    component.searchChange.subscribe((v: string) => emitted.push(v));

    const input: HTMLInputElement = fixture.nativeElement.querySelector('input');
    input.value = 'whey';
    input.dispatchEvent(new Event('input'));
    input.value = '';
    input.dispatchEvent(new Event('input'));

    expect(emitted).toEqual(['whey', '']);
  });

  it('should have the correct placeholder', () => {
    const input: HTMLInputElement = fixture.nativeElement.querySelector('input');
    expect(input.placeholder).toBe('Search by name');
  });
});

import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Navbar } from './navbar';
import { provideRouter } from '@angular/router';

describe('Navbar', () => {
  let component: Navbar;
  let fixture: ComponentFixture<Navbar>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Navbar],
      providers: [provideRouter([])],
    }).compileComponents();

    fixture = TestBed.createComponent(Navbar);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should render the brand name "FSP"', () => {
    const brand: HTMLElement = fixture.nativeElement.querySelector('.navbar-brand');
    expect(brand?.textContent?.trim()).toBe('FSP');
  });

  it('should have a Home link', () => {
    const links = Array.from(fixture.nativeElement.querySelectorAll('a')) as HTMLAnchorElement[];
    const homeLink = links.find(a => a.textContent?.trim() === 'Home');
    expect(homeLink).toBeTruthy();
  });

  it('should contain a Supplementation dropdown', () => {
    const nav: HTMLElement = fixture.nativeElement;
    expect(nav.textContent).toContain('Supplementation');
  });

  it('should contain a Protein dropdown', () => {
    const nav: HTMLElement = fixture.nativeElement;
    expect(nav.textContent).toContain('Protein');
  });

  it('should contain a Clothes dropdown', () => {
    const nav: HTMLElement = fixture.nativeElement;
    expect(nav.textContent).toContain('Clothes');
  });
});

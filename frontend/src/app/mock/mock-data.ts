// ─── Service-level mock responses ───────────────────────────────────────────

export const mockProteinResponse: any = {
  id: 'uuid-1',
  name: 'Whey Protein',
  price: 30,
  review: 4,
  description: '',
  flavour: 'Chocolate',
  isIsolate: false,
  isVegan: true,
  isNational: false,
};

export const mockVitaminResponse: any = {
  id: 'uuid-2',
  name: 'Vitamin C',
  price: 10,
  review: 4.5,
  description: '',
  vitamins: ['C'],
  isVegan: true,
  isNational: true,
};

export const mockHoodieResponse: any = {
  id: 'uuid-3',
  name: 'Blue Hoodie',
  price: 35,
  review: 4,
  description: '',
  hasHood: true,
  hasPockets: true,
};

export const mockTrouserResponse: any = {
  id: 'uuid-4',
  name: 'Black Trouser',
  price: 25,
  review: 3.5,
  description: '',
  isShort: false,
};

export const mockTshirtResponse: any = {
  id: 'uuid-5',
  name: 'White T-shirt',
  price: 20,
  review: 4,
  description: '',
  collarType: 'round',
};

// Used in ProductDetailService tests as a generic resolved value
export const mockProductDetailResult: any = {
  id: 'uuid-1',
  name: 'Test Product',
};

// ─── Component-level mock for ProductDetail ──────────────────────────────────

export const mockDetailProduct: any = {
  id: 'abc-123-uuid',
  name: 'Test Protein',
  price: 30,
  review: 4.5,
  description: 'A great protein shake',
  flavour: 'Chocolate',
  isIsolate: false,
  isVegan: true,
  isNational: false,
  ingredients: 'Whey, sugar',
  brand: { name: 'TestBrand' },
};

// ─── Catalog mock factories and datasets ─────────────────────────────────────

export function makeMockProduct(name: string, price: number, isVegan = false, isNational = false): any {
  return { id: 'uuid-cat', name, description: '', brand: {}, review: 4, price, comments: '', isNational, ingredients: '', isVegan, characteristics: [] };
}

export function makeMockClothes(name: string, price: number): any {
  return { id: 'uuid-cat', name, description: '', brand: {}, review: 4, material: {}, comments: [], price, size: {}, characteristics: [] };
}

export const mockCatalogProteins = [
  makeMockProduct('Protein Whey', 30, true, false),
  makeMockProduct('Protein Isolate', 40, false, true),
];

export const mockCatalogVitamins  = [makeMockProduct('Vitamin C', 10, true, true)];
export const mockCatalogTrousers  = [makeMockClothes('Black Trouser', 25)];
export const mockCatalogHoodies   = [makeMockClothes('Blue Hoodie', 35)];
export const mockCatalogTshirts   = [makeMockClothes('White Tshirt', 20)];

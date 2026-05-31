interface catalogProduct {
    id: string;
    name: string;
    description: string;
    price: number;
    review: number;
    brand: brand;
    type: string;
    isVegan: boolean;
    isNational: boolean;
    isIsolate?: boolean;
}
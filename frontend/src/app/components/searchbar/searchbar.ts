import { Component, EventEmitter, Output } from '@angular/core';

@Component({
  selector: 'app-searchbar',
  imports: [],
  templateUrl: './searchbar.html',
  styleUrl: './searchbar.scss',
})
export class Searchbar {
  @Output() searchChange = new EventEmitter<string>();

  onInput(event: Event): void {
    const term = (event.target as HTMLInputElement).value;
    this.searchChange.emit(term);
  }
}

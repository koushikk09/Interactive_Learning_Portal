import { Component } from '@angular/core';
import { SymbolCategory } from '../../models/symbol-catogory-model';
import { MathSymbolsService } from '../../services/math.symbols';
import { signal } from '@angular/core';

@Component({
  selector: 'app-symbols',
  imports: [],
  templateUrl: './symbols.html',
  styleUrl: './symbols.css',
})
export class Symbols {

categories = signal<SymbolCategory[]>([]);

  constructor(private symbolService: MathSymbolsService) {}

  ngOnInit(): void {
    this.loadSymbols();
  }

  loadSymbols() {
    this.symbolService.getAllSymbols().subscribe({
      next: (data) => {
        console.log('Loaded symbols', data);
        this.categories.set(data);
        console.log('Categories set', this.categories);
      },
      error: (err) => {
        console.error('Error loading symbols', err);
      }
    });
  }
}

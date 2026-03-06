import { MathSymbol } from './math-symbol.model';

export interface SymbolCategory {
  category: string;
  symbols: MathSymbol[];
}
import { Component, input } from '@angular/core';
import { DecimalPipe } from '@angular/common';

@Component({
  selector: 'app-wallet-card',
  standalone: true,
  imports: [DecimalPipe],
  templateUrl: './wallet-card.component.html',
})
export class WalletCardComponent {
  balance = input<number>(8566);
  currencySymbol = input<string>('$');
  cardNumber = input<string>('6785 0093 5673 1145');
  expiryDate = input<string>('06/2025');
}

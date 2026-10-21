import { Component, input } from '@angular/core';
import { WalletCardComponent } from '../wallet-card/wallet-card.component';

@Component({
  selector: 'app-wallet-overview',
  standalone: true,
  imports: [WalletCardComponent],
  templateUrl: './wallet-overview.component.html',
})
export class WalletOverviewComponent {
  balance = input<number>(8566);
  cardNumber = input<string>('6785 0093 5673 1145');
  expiryDate = input<string>('06/2025');
}

import { Component } from '@angular/core';
import { WalletOverviewComponent } from '../../shared/components/wallet-overview/wallet-overview.component';

@Component({
  selector: 'app-home',
  imports: [WalletOverviewComponent],
  templateUrl: './home.html',
})
export class Home {}

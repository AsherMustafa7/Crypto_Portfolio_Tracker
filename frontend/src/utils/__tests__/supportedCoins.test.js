import { describe, it, expect } from 'vitest';
import {
  SUPPORTED_COINS,
  getCoinById,
  getCoinBySymbol,
} from '../supportedCoins';

describe('supportedCoins registry', () => {
  it('contains all 12 canonical CoinGecko coins with unique coinId and symbol', () => {
    expect(SUPPORTED_COINS).toHaveLength(12);
    const ids = new Set(SUPPORTED_COINS.map((c) => c.coinId));
    const symbols = new Set(SUPPORTED_COINS.map((c) => c.symbol));
    expect(ids.size).toBe(12);
    expect(symbols.size).toBe(12);
  });

  it('finds coins by exact CoinGecko coinId', () => {
    expect(getCoinById('bitcoin')).toEqual({
      coinId: 'bitcoin',
      symbol: 'BTC',
      coinName: 'Bitcoin',
    });
    expect(getCoinById('avalanche-2')?.symbol).toBe('AVAX');
    expect(getCoinById('unknown-coin')).toBeNull();
  });

  it('finds coins by symbol case-insensitively', () => {
    expect(getCoinBySymbol('ETH')?.coinId).toBe('ethereum');
    expect(getCoinBySymbol('sol')?.coinName).toBe('Solana');
    expect(getCoinBySymbol('')).toBeNull();
    expect(getCoinBySymbol(null)).toBeNull();
  });
});

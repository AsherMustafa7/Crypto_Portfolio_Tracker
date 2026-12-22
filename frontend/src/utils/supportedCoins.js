/**
 * Canonical 12-coin CoinGecko registry shared across Holdings,
 * Live Markets, Price Alerts, Watchlist, and Excel Import/Export.
 */
export const SUPPORTED_COINS = [
  { coinId: 'bitcoin', symbol: 'BTC', coinName: 'Bitcoin' },
  { coinId: 'ethereum', symbol: 'ETH', coinName: 'Ethereum' },
  { coinId: 'solana', symbol: 'SOL', coinName: 'Solana' },
  { coinId: 'binancecoin', symbol: 'BNB', coinName: 'BNB' },
  { coinId: 'ripple', symbol: 'XRP', coinName: 'XRP' },
  { coinId: 'cardano', symbol: 'ADA', coinName: 'Cardano' },
  { coinId: 'dogecoin', symbol: 'DOGE', coinName: 'Dogecoin' },
  { coinId: 'avalanche-2', symbol: 'AVAX', coinName: 'Avalanche' },
  { coinId: 'polkadot', symbol: 'DOT', coinName: 'Polkadot' },
  { coinId: 'matic-network', symbol: 'MATIC', coinName: 'Polygon' },
  { coinId: 'chainlink', symbol: 'LINK', coinName: 'Chainlink' },
  { coinId: 'tether', symbol: 'USDT', coinName: 'Tether' },
];

export const getCoinById = (coinId) =>
  SUPPORTED_COINS.find((c) => c.coinId === coinId) || null;

export const getCoinBySymbol = (symbol) =>
  SUPPORTED_COINS.find(
    (c) => c.symbol.toUpperCase() === String(symbol || '').toUpperCase()
  ) || null;

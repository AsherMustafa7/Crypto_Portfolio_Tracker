/**
 * Shared formatting utilities for USD currency, P&L signs, percentages,
 * 8-decimal cryptocurrency quantities, and readable timestamps.
 */

export const formatUsd = (value) => {
  const num = Number(value ?? 0);
  if (Number.isNaN(num)) return '$0.00';
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD',
    minimumFractionDigits: 2,
    maximumFractionDigits: num > 0 && num < 1 ? 6 : 2,
  }).format(num);
};

export const formatSignedUsd = (value) => {
  const num = Number(value ?? 0);
  if (Number.isNaN(num)) return '$0.00';
  const sign = num > 0 ? '+' : num < 0 ? '-' : '';
  return `${sign}${formatUsd(Math.abs(num))}`;
};

export const formatPercent = (value) => {
  const num = Number(value ?? 0);
  if (Number.isNaN(num)) return '0.00%';
  const sign = num > 0 ? '+' : '';
  return `${sign}${num.toFixed(2)}%`;
};

export const formatCryptoQty = (value) => {
  const num = Number(value ?? 0);
  if (Number.isNaN(num)) return '0';
  return num.toLocaleString('en-US', {
    minimumFractionDigits: 0,
    maximumFractionDigits: 8,
  });
};

export const formatDateTime = (isoString) => {
  if (!isoString) return '—';
  const date = new Date(isoString);
  if (Number.isNaN(date.getTime())) return isoString;
  return date.toLocaleString('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
};

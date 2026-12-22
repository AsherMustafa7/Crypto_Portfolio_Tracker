import { describe, it, expect } from 'vitest';
import {
  formatUsd,
  formatSignedUsd,
  formatPercent,
  formatCryptoQty,
  formatDateTime,
} from '../formatters';

describe('formatters utility', () => {
  describe('formatUsd', () => {
    it('formats standard USD values to 2 decimal places', () => {
      expect(formatUsd(18450.5)).toBe('$18,450.50');
      expect(formatUsd(0)).toBe('$0.00');
    });

    it('preserves extra decimals for sub-dollar crypto prices', () => {
      expect(formatUsd(0.084521)).toBe('$0.084521');
    });

    it('handles null, undefined, and NaN gracefully', () => {
      expect(formatUsd(null)).toBe('$0.00');
      expect(formatUsd(undefined)).toBe('$0.00');
      expect(formatUsd('invalid')).toBe('$0.00');
    });
  });

  describe('formatSignedUsd', () => {
    it('prefixes positive values with + and negative values with -', () => {
      expect(formatSignedUsd(3450.5)).toBe('+$3,450.50');
      expect(formatSignedUsd(-125.75)).toBe('-$125.75');
      expect(formatSignedUsd(0)).toBe('$0.00');
    });

    it('returns $0.00 for non-numeric input', () => {
      expect(formatSignedUsd('not-a-number')).toBe('$0.00');
    });
  });

  describe('formatPercent', () => {
    it('formats positive, negative, and zero percentages cleanly', () => {
      expect(formatPercent(23)).toBe('+23.00%');
      expect(formatPercent(-4.2)).toBe('-4.20%');
      expect(formatPercent(0)).toBe('0.00%');
    });

    it('handles invalid values safely', () => {
      expect(formatPercent(null)).toBe('0.00%');
      expect(formatPercent('abc')).toBe('0.00%');
    });
  });

  describe('formatCryptoQty', () => {
    it('preserves up to 8 decimal places for fractional crypto holdings', () => {
      expect(formatCryptoQty(0.00045123)).toBe('0.00045123');
      expect(formatCryptoQty(2.5)).toBe('2.5');
      expect(formatCryptoQty(0)).toBe('0');
    });

    it('handles invalid input cleanly', () => {
      expect(formatCryptoQty('xyz')).toBe('0');
    });
  });

  describe('formatDateTime', () => {
    it('returns em-dash for empty input and formatted date for valid ISO', () => {
      expect(formatDateTime(null)).toBe('—');
      expect(formatDateTime('')).toBe('—');
      const formatted = formatDateTime('2026-12-05T12:30:00');
      expect(formatted).toContain('2026');
    });

    it('falls back to original string on unparseable date', () => {
      expect(formatDateTime('not-a-date')).toBe('not-a-date');
    });
  });
});

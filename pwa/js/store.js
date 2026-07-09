/** Локальное хранилище (localStorage). */

const KEY = 'neurodietolog_pwa_v1';

import { defaultProfile, defaultSettings, epochDay } from './data.js';

export function loadState() {
  try {
    const raw = localStorage.getItem(KEY);
    if (!raw) return emptyState();
    const parsed = JSON.parse(raw);
    return {
      profile: { ...defaultProfile(), ...parsed.profile },
      settings: { ...defaultSettings(), ...parsed.settings },
      entries: Array.isArray(parsed.entries) ? parsed.entries : [],
      customFoods: Array.isArray(parsed.customFoods) ? parsed.customFoods : [],
      selectedDate: parsed.selectedDate ?? epochDay(),
    };
  } catch {
    return emptyState();
  }
}

export function saveState(state) {
  localStorage.setItem(KEY, JSON.stringify(state));
}

export function emptyState() {
  return {
    profile: defaultProfile(),
    settings: defaultSettings(),
    entries: [],
    customFoods: [],
    selectedDate: epochDay(),
  };
}

export function clearAll() {
  localStorage.removeItem(KEY);
}

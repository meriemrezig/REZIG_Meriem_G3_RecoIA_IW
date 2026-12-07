import { Level, Modality } from './models';

export const LEVELS: Record<Level, string> = {
  DEBUTANT: 'Débutant',
  INTERMEDIAIRE: 'Intermédiaire',
  AVANCE: 'Avancé',
};

export const MODALITIES: Record<Modality, string> = {
  EN_LIGNE: 'En ligne',
  PRESENTIEL: 'Présentiel',
  HYBRIDE: 'Hybride',
};

export const LEVEL_OPTIONS = Object.entries(LEVELS) as [Level, string][];
export const MODALITY_OPTIONS = Object.entries(MODALITIES) as [Modality, string][];

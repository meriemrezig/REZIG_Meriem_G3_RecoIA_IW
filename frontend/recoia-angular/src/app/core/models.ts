/** Types des échanges avec le backend : ils reflètent les DTO Java. */
export type Role = 'ADMIN' | 'ETUDIANT';
export type Level = 'DEBUTANT' | 'INTERMEDIAIRE' | 'AVANCE';
export type Modality = 'EN_LIGNE' | 'PRESENTIEL' | 'HYBRIDE';

export interface User {
  id: number;
  email: string;
  firstName: string;
  lastName: string;
  role: Role;
  level: Level | null;
  fieldOfStudy: string | null;
  academicBackground: string | null;
  goal: string | null;
  preferredModality: Modality | null;
  maxDurationHours: number | null;
  skills: string[];
  interests: string[];
  preferredCategories: string[];
  createdAt: string;
}

export type ProfileUpdate = Omit<User, 'id' | 'email' | 'role' | 'createdAt'>;
export type Registration = ProfileUpdate & { email: string; password: string };

export interface AuthResponse {
  token: string;
  expiresAt: string;
  user: User;
}

export interface Category {
  id: number;
  name: string;
  description: string | null;
}

export interface Formation {
  id: number;
  title: string;
  description: string;
  categoryId: number;
  categoryName: string;
  level: Level;
  modality: Modality;
  durationHours: number;
  provider: string;
  language: string;
  imageUrl: string | null;
  videoUrl: string | null;
  keywords: string[];
}

export type FormationInput = Omit<Formation, 'id' | 'categoryName'>;

export interface FormationFilter {
  search: string;
  categoryId: number | null;
  level: Level | null;
  modality: Modality | null;
  maxDuration: number | null;
  sort: 'recent' | 'title' | 'duration';
  page: number;
  size: number;
}

export interface Page<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface Highlights {
  totalFormations: number;
  categories: Category[];
  latest: Formation[];
}

export interface ImportReport {
  total: number;
  imported: number;
  skipped: number;
  errors: string[];
}

export interface Rating {
  formationId: number;
  score: number;
  comment: string | null;
}

export interface Feedback {
  formationId: number;
  liked: boolean;
}

export interface MyInteractions {
  favoriteIds: number[];
  ratings: Rating[];
  feedbacks: Feedback[];
  recentConsultations: { formationId: number; viewedAt: string }[];
}

export interface RatingSummary {
  formationId: number;
  average: number;
  count: number;
}

export interface ScoreDetails {
  contentScore: number;
  favoriteBonus: number;
  ratingBonus: number;
  likedBonus: number;
  preferenceBonus: number;
  qualityBonus: number;
  rejectionPenalty: number;
  seenPenalty: number;
}

export interface Recommendation {
  rank: number;
  formation: Omit<Formation, 'categoryId' | 'language' | 'videoUrl' | 'keywords'>;
  score: number;
  cosineSimilarity: number;
  details: ScoreDetails;
  matchedTerms: string[];
  explanation: string;
  feedback: boolean | null;
  favorite: boolean;
}

export interface RecommendationList {
  generatedAt: string;
  profileComplete: boolean;
  items: Recommendation[];
}

export interface HistoryEntry {
  formationId: number;
  title: string;
  score: number;
  current: boolean;
  timesRecommended: number;
  firstRecommendedAt: string;
  lastRecommendedAt: string;
}

export interface PlatformStats {
  totalStudents: number;
  totalFormations: number;
  totalConsultations: number;
  totalFavorites: number;
  totalRatings: number;
  averageRating: number;
  totalRecommendations: number;
  averageRecommendationScore: number;
  acceptedRecommendations: number;
  rejectedRecommendations: number;
  acceptanceRate: number;
}

export interface FormationStat {
  formationId: string;
  title: string;
  category: string;
  count: number;
}

export interface CategoryStat {
  category: string;
  formations: number;
  consultations: number;
}

export interface Snapshot {
  capturedAt: string;
  totalStudents: number;
  totalConsultations: number;
  totalFavorites: number;
  totalRatings: number;
  acceptedRecommendations: number;
  rejectedRecommendations: number;
}

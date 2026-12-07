import { NonNullableFormBuilder, Validators } from '@angular/forms';
import { Level, Modality, User } from '../core/models';

/** Formulaire du profil, partagé entre l'inscription et la page « Mon profil ». */
export function createProfileForm(fb: NonNullableFormBuilder) {
  return fb.group({
    firstName: ['', [Validators.required, Validators.maxLength(80)]],
    lastName: ['', [Validators.required, Validators.maxLength(80)]],
    level: fb.control<Level | null>(null),
    fieldOfStudy: ['', Validators.maxLength(160)],
    academicBackground: ['', Validators.maxLength(1000)],
    goal: ['', Validators.maxLength(500)],
    preferredModality: fb.control<Modality | null>(null),
    maxDurationHours: fb.control<number | null>(null, [Validators.min(1), Validators.max(2000)]),
    skills: fb.control<string[]>([]),
    interests: fb.control<string[]>([]),
    preferredCategories: fb.control<string[]>([]),
  });
}

export type ProfileForm = ReturnType<typeof createProfileForm>;

export function fillProfileForm(form: ProfileForm, user: User): void {
  form.reset({
    ...user,
    fieldOfStudy: user.fieldOfStudy ?? '',
    academicBackground: user.academicBackground ?? '',
    goal: user.goal ?? '',
  });
}

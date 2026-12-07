import { FormArray, UntypedFormControl } from '@angular/forms';

import { activityCodeValidators } from '@shared/components/activity-codes-input/activity-codes-input.validators';

export const addCodeFormControl = (code?: string): UntypedFormControl => {
  return new UntypedFormControl(code ?? null, { validators: activityCodeValidators });
};

export const markInvalidSicCodes = (codeFormArray: FormArray, invalidCodes: string[]): void => {
  codeFormArray.controls
    .filter((control) => invalidCodes.includes(control.value))
    .forEach((control) => control.setErrors({ ...control.errors, invalidSicCode: 'Enter a valid SIC code' }));
};

export const removeInvalidSicCodes = (codeFormArray: FormArray, invalidCodes: string[]): void => {
  for (let i = codeFormArray.length - 1; i >= 0; i--) {
    if (invalidCodes.includes(codeFormArray.at(i).value)) {
      codeFormArray.removeAt(i);
    }
  }

  if (codeFormArray.length === 0) {
    codeFormArray.push(addCodeFormControl());
  }
};

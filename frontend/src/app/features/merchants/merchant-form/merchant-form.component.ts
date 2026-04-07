import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { MerchantService } from '../../../core/services/merchant.service';

@Component({
  selector: 'app-merchant-form',
  templateUrl: './merchant-form.component.html',
  styleUrls: ['./merchant-form.component.scss']
})
export class MerchantFormComponent implements OnInit {
  form: FormGroup;
  loading = false;
  error = '';
  isEdit = false;
  merchantId: number | null = null;

  constructor(
    private fb: FormBuilder,
    private merchantService: MerchantService,
    private route: ActivatedRoute,
    private router: Router
  ) {
    this.form = this.fb.group({
      name:        ['', [Validators.required, Validators.minLength(2)]],
      description: [''],
      email:       ['', [Validators.required, Validators.email]],
      phone:       ['']
    });
  }

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.isEdit = true;
      this.merchantId = +id;
      this.merchantService.getById(this.merchantId).subscribe({
        next: (m) => this.form.patchValue(m),
        error: (err: Error) => this.error = err.message
      });
    }
  }

  submit(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }

    this.loading = true;
    this.error = '';

    const action = this.isEdit
      ? this.merchantService.update(this.merchantId!, this.form.value)
      : this.merchantService.create(this.form.value);

    action.subscribe({
      next: () => this.router.navigate(['/merchants']),
      error: (err: Error) => { this.error = err.message; this.loading = false; }
    });
  }

  get name()  { return this.form.get('name')!; }
  get email() { return this.form.get('email')!; }
}

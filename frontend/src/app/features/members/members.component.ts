import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';

import { ApiError } from '../../core/models/api-error.model';
import { Member, MemberRequest, MemberStatus } from '../../core/models/member.model';
import { MemberApiService } from '../../core/services/member-api.service';

@Component({
  selector: 'app-members',
  templateUrl: './members.component.html'
})
export class MembersComponent implements OnInit {
  members: Member[] = [];
  selectedMember: Member | null = null;
  editingMemberId: number | null = null;
  loading = false;
  submitting = false;
  successMessage = '';
  errorMessage = '';

  readonly form: FormGroup;

  constructor(
    private readonly formBuilder: FormBuilder,
    private readonly memberApi: MemberApiService
  ) {
    this.form = this.formBuilder.nonNullable.group({
      name: ['', [Validators.required]],
      email: ['', [Validators.required, Validators.email]],
      status: ['ACTIVE' as MemberStatus]
    });
  }

  ngOnInit(): void {
    this.loadMembers();
  }

  loadMembers(): void {
    this.loading = true;
    this.memberApi.list().subscribe({
      next: (members) => {
        this.members = members;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Unable to load members.';
        this.loading = false;
      }
    });
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.submitting = true;
    this.successMessage = '';
    this.errorMessage = '';
    const rawValue = this.form.getRawValue();
    const payload: MemberRequest = {
      name: rawValue.name,
      email: rawValue.email,
      status: rawValue.status as MemberStatus
    };

    const request = this.editingMemberId
      ? this.memberApi.update(this.editingMemberId, payload)
      : this.memberApi.create(payload);

    request.subscribe({
      next: () => {
        this.successMessage = this.editingMemberId ? 'Member updated successfully.' : 'Member created successfully.';
        this.submitting = false;
        this.resetForm();
        this.loadMembers();
      },
      error: (error: { error?: ApiError }) => {
        this.errorMessage = error.error?.message ?? 'Unable to save member.';
        this.submitting = false;
      }
    });
  }

  edit(member: Member): void {
    this.editingMemberId = member.id;
    this.selectedMember = member;
    this.form.patchValue({
      name: member.name,
      email: member.email,
      status: member.status
    });
  }

  view(member: Member): void {
    this.selectedMember = member;
  }

  deactivate(member: Member): void {
    this.memberApi.deactivate(member.id).subscribe({
      next: () => {
        this.successMessage = 'Member deactivated successfully.';
        this.loadMembers();
      },
      error: (error: { error?: ApiError }) => {
        this.errorMessage = error.error?.message ?? 'Unable to deactivate member.';
      }
    });
  }

  resetForm(): void {
    this.editingMemberId = null;
    this.form.reset({
      name: '',
      email: '',
      status: 'ACTIVE'
    });
  }
}

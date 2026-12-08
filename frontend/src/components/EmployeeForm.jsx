import { useState } from 'react';
import { createEmployee, updateEmployee, photoSrc } from '../api.js';

const NAME_RE = /^[A-Za-z][A-Za-z .'-]*$/;
const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function validate(v, isEdit) {
  const e = {};
  if (!v.firstName.trim()) e.firstName = 'First name is required';
  else if (!NAME_RE.test(v.firstName.trim())) e.firstName = "Letters, spaces, '.', ''' and '-' only";
  if (!v.lastName.trim()) e.lastName = 'Last name is required';
  else if (!NAME_RE.test(v.lastName.trim())) e.lastName = "Letters, spaces, '.', ''' and '-' only";
  if (!v.email.trim()) e.email = 'Email is required';
  else if (!EMAIL_RE.test(v.email.trim())) e.email = 'Enter a valid email address';
  if (!v.title.trim()) e.title = 'Title is required';
  if (!v.departmentId) e.departmentId = 'Select a department';
  if (isEdit && !/^[A-Za-z0-9_-]{3,20}$/.test(v.employeeCode.trim())) e.employeeCode = '3-20 letters, digits, - or _';
  if (v.photo) {
    if (!['image/jpeg', 'image/png'].includes(v.photo.type)) e.photo = 'Photograph must be a JPG or PNG image';
    else if (v.photo.size > 2 * 1024 * 1024) e.photo = 'Photograph must be 2 MB or smaller';
  }
  return e;
}

export default function EmployeeForm({ employee, departments, onCancel, onSaved }) {
  const isEdit = !!employee;
  const [v, setV] = useState({
    employeeCode: employee?.employeeCode || '',
    firstName: employee?.firstName || '',
    lastName: employee?.lastName || '',
    email: employee?.email || '',
    title: employee?.title || '',
    departmentId: employee?.departmentId ? String(employee.departmentId) : '',
    photo: null,
  });
  const [errors, setErrors] = useState({});
  const [serverError, setServerError] = useState(null);
  const [saving, setSaving] = useState(false);

  const set = (k) => (ev) => setV({ ...v, [k]: ev.target.value });

  const submit = async (ev) => {
    ev.preventDefault();
    setServerError(null);
    const errs = validate(v, isEdit);
    setErrors(errs);
    if (Object.keys(errs).length) return;
    setSaving(true);
    try {
      if (isEdit) await updateEmployee(employee.id, v);
      else await createEmployee(v);
      onSaved(isEdit ? 'Employee updated.' : 'Employee registered.');
    } catch (e) {
      setErrors(e.fieldErrors || {});
      setServerError(e.message);
    } finally { setSaving(false); }
  };

  const field = (name, label, input) => (
    <label className="field">
      <span>{label}</span>
      {input}
      {errors[name] && <em className="err">{errors[name]}</em>}
    </label>
  );

  return (
    <form className="card form" onSubmit={submit} noValidate>
      <h3>{isEdit ? 'Edit Employee' : 'Register Employee'}</h3>
      {serverError && <div className="alert error">{serverError}</div>}

      {isEdit
        ? field('employeeCode', 'Employee Id', <input value={v.employeeCode} onChange={set('employeeCode')} />)
        : <p className="hint">Employee Id will be assigned automatically.</p>}
      {field('firstName', 'First name', <input value={v.firstName} maxLength={50} onChange={set('firstName')} />)}
      {field('lastName', 'Last name', <input value={v.lastName} maxLength={50} onChange={set('lastName')} />)}
      {field('email', 'Email', <input type="email" value={v.email} maxLength={100} onChange={set('email')} />)}
      {field('title', 'Title', <input value={v.title} maxLength={100} onChange={set('title')} />)}
      {field('departmentId', 'Department',
        <select value={v.departmentId} onChange={set('departmentId')}>
          <option value="">-- select --</option>
          {departments.map((d) => (
            <option key={d.id} value={d.id}>{d.name} ({d.occupied}/{d.capacity} filled)</option>
          ))}
        </select>)}
      {field('photo', 'Photograph (JPG/PNG, max 2 MB)',
        <>
          {isEdit && employee.photoUrl && <img className="preview" src={photoSrc(employee.photoUrl)} alt="current" />}
          <input type="file" accept="image/jpeg,image/png" onChange={(ev) => setV({ ...v, photo: ev.target.files[0] || null })} />
        </>)}

      <div className="row">
        <button type="button" className="btn" onClick={onCancel} disabled={saving}>Cancel</button>
        <button type="submit" className="btn primary" disabled={saving}>{saving ? 'Saving...' : 'Save'}</button>
      </div>
    </form>
  );
}

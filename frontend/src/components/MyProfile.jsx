import { useEffect, useState } from 'react';
import { getMyEmployee, photoSrc } from '../api.js';

/** Normal user view: read-only own employee record. */
export default function MyProfile() {
  const [emp, setEmp] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => { getMyEmployee().then(setEmp).catch((e) => setError(e.message)); }, []);

  if (error) return <div className="card"><div className="alert error">{error}</div></div>;
  if (!emp) return <div className="center">Loading...</div>;

  return (
    <div className="card profile">
      {emp.photoUrl ? <img className="avatar" src={photoSrc(emp.photoUrl)} alt="" /> : <div className="avatar ph">{emp.firstName[0]}</div>}
      <h3>{emp.firstName} {emp.lastName}</h3>
      <dl>
        <dt>Employee Id</dt><dd>{emp.employeeCode}</dd>
        <dt>Email</dt><dd>{emp.email}</dd>
        <dt>Title</dt><dd>{emp.title}</dd>
        <dt>Department</dt><dd>{emp.departmentName}</dd>
      </dl>
      <p className="hint">Only administrators can modify employee details.</p>
    </div>
  );
}

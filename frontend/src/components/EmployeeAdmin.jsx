import { useCallback, useEffect, useState } from 'react';
import { listEmployees, getDepartments, deleteEmployee, photoSrc } from '../api.js';
import EmployeeForm from './EmployeeForm.jsx';

export default function EmployeeAdmin() {
  const [departments, setDepartments] = useState([]);
  const [data, setData] = useState({ content: [], totalPages: 0 });
  const [q, setQ] = useState('');
  const [deptFilter, setDeptFilter] = useState('');
  const [page, setPage] = useState(0);
  const [editing, setEditing] = useState(null); // null = list, {} = new, {...emp} = edit
  const [msg, setMsg] = useState(null);         // {type, text}
  const [loading, setLoading] = useState(false);

  const loadDepartments = () => getDepartments().then(setDepartments).catch((e) => setMsg({ type: 'error', text: e.message }));

  const load = useCallback(() => {
    setLoading(true);
    listEmployees({ q, departmentId: deptFilter, page })
      .then(setData)
      .catch((e) => setMsg({ type: 'error', text: e.message }))
      .finally(() => setLoading(false));
  }, [q, deptFilter, page]);

  useEffect(() => { loadDepartments(); }, []);
  useEffect(() => { const t = setTimeout(load, 250); return () => clearTimeout(t); }, [load]);

  const onSaved = (text) => {
    setEditing(null); setMsg({ type: 'success', text });
    loadDepartments(); load();
  };

  const remove = async (emp) => {
    if (!window.confirm(`Delete ${emp.firstName} ${emp.lastName} (${emp.employeeCode})?`)) return;
    try {
      await deleteEmployee(emp.id);
      setMsg({ type: 'success', text: 'Employee deleted.' });
      loadDepartments(); load();
    } catch (e) { setMsg({ type: 'error', text: e.message }); }
  };

  if (editing) {
    return <EmployeeForm employee={editing.id ? editing : null} departments={departments}
                         onCancel={() => setEditing(null)} onSaved={onSaved} />;
  }

  return (
    <div className="card">
      <div className="toolbar">
        <input placeholder="Search name, email or employee id" value={q}
               onChange={(e) => { setQ(e.target.value); setPage(0); }} />
        <select value={deptFilter} onChange={(e) => { setDeptFilter(e.target.value); setPage(0); }}>
          <option value="">All departments</option>
          {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
        </select>
        <button className="btn primary" onClick={() => { setMsg(null); setEditing({}); }}>+ Register Employee</button>
      </div>

      {msg && <div className={`alert ${msg.type}`}>{msg.text}</div>}

      <table>
        <thead><tr><th></th><th>Employee Id</th><th>Name</th><th>Email</th><th>Title</th><th>Department</th><th></th></tr></thead>
        <tbody>
          {data.content.map((e) => (
            <tr key={e.id}>
              <td>{e.photoUrl ? <img className="thumb" src={photoSrc(e.photoUrl)} alt="" /> : <div className="thumb ph">{e.firstName[0]}</div>}</td>
              <td>{e.employeeCode}</td>
              <td>{e.firstName} {e.lastName}</td>
              <td>{e.email}</td>
              <td>{e.title}</td>
              <td>{e.departmentName}</td>
              <td className="actions">
                <button className="btn" onClick={() => { setMsg(null); setEditing(e); }}>Edit</button>
                <button className="btn danger" onClick={() => remove(e)}>Delete</button>
              </td>
            </tr>
          ))}
          {!loading && data.content.length === 0 && <tr><td colSpan="7" className="empty">No employees found.</td></tr>}
        </tbody>
      </table>

      <div className="pager">
        <button className="btn" disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
        <span>Page {data.totalPages === 0 ? 0 : page + 1} of {data.totalPages}</span>
        <button className="btn" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next</button>
      </div>

      <h4>Department seats</h4>
      <div className="seats">
        {departments.map((d) => (
          <span key={d.id} className={`chip ${d.available === 0 ? 'full' : ''}`}>{d.name}: {d.occupied}/{d.capacity}</span>
        ))}
      </div>
    </div>
  );
}

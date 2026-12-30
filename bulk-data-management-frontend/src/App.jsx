import { useCallback, useEffect, useMemo, useState } from "react";
import { employeeApi, getApiError } from "./api";
import {
  Users,
  Plus,
  RefreshCw,
  Search,
  Trash2,
  Pencil,
  X,
  Save,
  Upload,
  Download,
  Database,
  CheckCircle2,
  AlertCircle,
} from "lucide-react";

const emptyEmployee = () => ({
  name: "",
  email: "",
  department: "",
  salary: "",
});

function toPayload(row, includeId = false) {
  const employee = {
    name: row.name.trim(),
    email: row.email.trim(),
    department: row.department.trim(),
    salary: Number(row.salary),
  };
  if (includeId && row.id != null) employee.id = Number(row.id);
  return employee;
}

function validateRows(rows) {
  for (let i = 0; i < rows.length; i += 1) {
    const r = rows[i];
    if (!r.name?.trim() || r.name.trim().length < 2)
      return `Row ${i + 1}: name must contain at least 2 characters.`;
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(r.email || ""))
      return `Row ${i + 1}: enter a valid email address.`;
    if (!r.department?.trim()) return `Row ${i + 1}: department is required.`;
    if (!Number.isFinite(Number(r.salary)) || Number(r.salary) <= 0)
      return `Row ${i + 1}: salary must be greater than zero.`;
  }
  const emails = rows.map((r) => r.email.trim().toLowerCase());
  if (new Set(emails).size !== emails.length)
    return "The bulk list contains duplicate email addresses.";
  return "";
}

function App() {
  const [employees, setEmployees] = useState([]);
  const [drafts, setDrafts] = useState([emptyEmployee()]);
  const [selected, setSelected] = useState([]);
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState(null);
  const [editing, setEditing] = useState(null);

  const loadEmployees = useCallback(async () => {
    setLoading(true);
    try {
      const data = await employeeApi.getAll();
      setEmployees(Array.isArray(data) ? data : []);
      setSelected([]);
    } catch (error) {
      setMessage({ type: "error", text: getApiError(error) });
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadEmployees();
  }, [loadEmployees]);

  const filtered = useMemo(() => {
    const q = search.toLowerCase().trim();
    if (!q) return employees;
    return employees.filter((e) =>
      [e.name, e.email, e.department, String(e.id)].some((v) =>
        String(v ?? "")
          .toLowerCase()
          .includes(q),
      ),
    );
  }, [employees, search]);

  const updateDraft = (index, field, value) => {
    setDrafts((current) =>
      current.map((row, i) => (i === index ? { ...row, [field]: value } : row)),
    );
  };

  const addDraft = () => setDrafts((current) => [...current, emptyEmployee()]);
  const removeDraft = (index) =>
    setDrafts((current) =>
      current.length === 1
        ? [emptyEmployee()]
        : current.filter((_, i) => i !== index),
    );

  const submitBulk = async () => {
    const rows = drafts.filter((r) =>
      Object.values(r).some((v) => String(v).trim() !== ""),
    );
    if (!rows.length)
      return setMessage({
        type: "error",
        text: "Add at least one employee before submitting.",
      });
    const validation = validateRows(rows);
    if (validation) return setMessage({ type: "error", text: validation });
    setSaving(true);
    setMessage(null);
    try {
      await employeeApi.createBulk(rows.map((r) => toPayload(r)));
      setDrafts([emptyEmployee()]);
      setMessage({
        type: "success",
        text: `${rows.length} employee record(s) added successfully.`,
      });
      await loadEmployees();
    } catch (error) {
      setMessage({ type: "error", text: getApiError(error) });
    } finally {
      setSaving(false);
    }
  };

  const startEdit = (employee) => {
    setEditing({ ...employee, salary: String(employee.salary) });
    window.scrollTo({ top: 0, behavior: "smooth" });
  };

  const saveEdit = async () => {
    const validation = validateRows([editing]);
    if (validation) return setMessage({ type: "error", text: validation });
    setSaving(true);
    setMessage(null);
    try {
      await employeeApi.updateBulk([toPayload(editing, true)]);
      setEditing(null);
      setMessage({ type: "success", text: "Employee updated successfully." });
      await loadEmployees();
    } catch (error) {
      setMessage({ type: "error", text: getApiError(error) });
    } finally {
      setSaving(false);
    }
  };

  const deleteEmployee = async (id) => {
    if (!window.confirm("Delete this employee record?")) return;
    try {
      await employeeApi.deleteOne(id);
      setMessage({ type: "success", text: "Employee deleted successfully." });
      await loadEmployees();
    } catch (error) {
      setMessage({ type: "error", text: getApiError(error) });
    }
  };

  const deleteSelected = async () => {
    if (
      !selected.length ||
      !window.confirm(`Delete ${selected.length} selected record(s)?`)
    )
      return;
    try {
      await employeeApi.deleteBulk(selected);
      setMessage({
        type: "success",
        text: `${selected.length} record(s) deleted successfully.`,
      });
      await loadEmployees();
    } catch (error) {
      setMessage({ type: "error", text: getApiError(error) });
    }
  };

  const toggleSelected = (id) =>
    setSelected((current) =>
      current.includes(id) ? current.filter((x) => x !== id) : [...current, id],
    );

  const toggleAll = () => {
    const visibleIds = filtered.map((e) => e.id);
    const allSelected =
      visibleIds.length > 0 && visibleIds.every((id) => selected.includes(id));
    setSelected((current) =>
      allSelected
        ? current.filter((id) => !visibleIds.includes(id))
        : [...new Set([...current, ...visibleIds])],
    );
  };

  const importCsv = async (file) => {
    if (!file) return;
    try {
      const text = await file.text();
      const lines = text.trim().split(/\r?\n/);
      if (lines.length < 2)
        throw new Error("CSV must include a header and at least one data row.");
      const headers = lines[0].split(",").map((h) => h.trim().toLowerCase());
      const required = ["name", "email", "department", "salary"];
      if (!required.every((h) => headers.includes(h)))
        throw new Error(
          "CSV headers must include: name,email,department,salary",
        );
      const rows = lines
        .slice(1)
        .filter(Boolean)
        .map((line) => {
          const values = line.split(",");
          return Object.fromEntries(
            required.map((key) => [
              key,
              values[headers.indexOf(key)]?.trim() || "",
            ]),
          );
        });
      const validation = validateRows(rows);
      if (validation) throw new Error(validation);
      setDrafts(rows);
      setMessage({
        type: "success",
        text: `${rows.length} row(s) loaded from CSV. Review them and click Add records.`,
      });
    } catch (error) {
      setMessage({
        type: "error",
        text: error.message || "Unable to read CSV.",
      });
    }
  };

  const exportCsv = () => {
    const headers = ["id", "name", "email", "department", "salary"];
    const rows = employees.map((e) =>
      headers.map((h) => JSON.stringify(e[h] ?? "")).join(","),
    );
    const blob = new Blob([[headers.join(","), ...rows].join("\n")], {
      type: "text/csv;charset=utf-8;",
    });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = "employees.csv";
    link.click();
    URL.revokeObjectURL(url);
  };

  const totalSalary = employees.reduce(
    (sum, e) => sum + Number(e.salary || 0),
    0,
  );

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">
            <Database size={21} />
          </div>
          <span>DataPilot</span>
        </div>
        <div className="side-label">WORKSPACE</div>
        <div className="nav-item active">
          <Users size={18} /> Employee records
        </div>
        <div className="sidebar-bottom">
          <span className="status-dot" /> API connection configured
        </div>
      </aside>

      <main className="main-content">
        <header className="topbar">
          <div>
            <div className="eyebrow">WORKSPACE / EMPLOYEES</div>
            <h1>Bulk data management</h1>
            <p>Manage employee records from one place.</p>
          </div>
          <div className="topbar-actions">
            <a
              className="btn btn-light"
              href={
                import.meta.env.VITE_SWAGGER_URL ||
                "http://localhost:8080/swagger-ui.html"
              }
              target="_blank"
              rel="noopener noreferrer"
            >
              API Documentation
            </a>

            <button
              className="btn btn-light"
              onClick={loadEmployees}
              disabled={loading}
            >
              <RefreshCw size={16} className={loading ? "spin" : ""} />
              Refresh
            </button>
          </div>
        </header>

        {message && (
          <div className={`alert ${message.type}`}>
            <span>
              {message.type === "success" ? (
                <CheckCircle2 size={18} />
              ) : (
                <AlertCircle size={18} />
              )}
            </span>
            {message.text}
            <button onClick={() => setMessage(null)} aria-label="Dismiss">
              <X size={16} />
            </button>
          </div>
        )}

        <section className="stats-grid">
          <div className="stat-card">
            <div className="stat-icon purple">
              <Users size={19} />
            </div>
            <div>
              <span>Total employees</span>
              <strong>{employees.length}</strong>
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-icon blue">
              <Database size={19} />
            </div>
            <div>
              <span>Departments</span>
              <strong>
                {new Set(employees.map((e) => e.department)).size}
              </strong>
            </div>
          </div>
          <div className="stat-card">
            <div className="stat-icon green">₹</div>
            <div>
              <span>Combined salary</span>
              <strong>
                {totalSalary.toLocaleString("en-IN", {
                  maximumFractionDigits: 2,
                })}
              </strong>
            </div>
          </div>
        </section>

        {editing && (
          <section className="panel edit-panel">
            <div className="panel-heading">
              <div>
                <span className="section-kicker">UPDATE RECORD</span>
                <h2>Edit employee #{editing.id}</h2>
              </div>
              <button className="icon-btn" onClick={() => setEditing(null)}>
                <X size={18} />
              </button>
            </div>
            <EmployeeFields
              value={editing}
              onChange={(field, value) =>
                setEditing((current) => ({ ...current, [field]: value }))
              }
            />
            <div className="form-actions">
              <button
                className="btn btn-light"
                onClick={() => setEditing(null)}
              >
                Cancel
              </button>
              <button
                className="btn btn-primary"
                onClick={saveEdit}
                disabled={saving}
              >
                <Save size={16} /> Save changes
              </button>
            </div>
          </section>
        )}

        <section className="panel">
          <div className="panel-heading">
            <div>
              <span className="section-kicker">BULK CREATE</span>
              <h2>Add employee records</h2>
              <p>
                Add multiple employees in one request, or import a CSV file.
              </p>
            </div>
            <label className="btn btn-light upload-btn">
              <Upload size={16} /> Import CSV
              <input
                type="file"
                accept=".csv,text/csv"
                onChange={(e) => {
                  importCsv(e.target.files?.[0]);
                  e.target.value = "";
                }}
              />
            </label>
          </div>
          <div className="bulk-list">
            {drafts.map((row, index) => (
              <div className="draft-row" key={index}>
                <div className="row-number">
                  {String(index + 1).padStart(2, "0")}
                </div>
                <EmployeeFields
                  value={row}
                  onChange={(field, value) => updateDraft(index, field, value)}
                />
                <button
                  className="icon-btn remove-btn"
                  title="Remove row"
                  onClick={() => removeDraft(index)}
                >
                  <X size={17} />
                </button>
              </div>
            ))}
          </div>
          <div className="form-actions bulk-actions">
            <button className="btn btn-light" onClick={addDraft}>
              <Plus size={16} /> Add another row
            </button>
            <button
              className="btn btn-primary"
              onClick={submitBulk}
              disabled={saving}
            >
              {saving ? (
                "Saving..."
              ) : (
                <>
                  <Plus size={16} /> Add records
                </>
              )}
            </button>
          </div>
          <p className="helper-text">
            Required fields: name, email, department and salary. Salary must be
            greater than zero.
          </p>
        </section>

        <section className="panel table-panel">
          <div className="panel-heading table-heading">
            <div>
              <span className="section-kicker">DIRECTORY</span>
              <h2>
                Employee records{" "}
                <span className="count-pill">{employees.length}</span>
              </h2>
              <p>View, search, update or remove saved records.</p>
            </div>
            <button
              className="btn btn-light"
              onClick={exportCsv}
              disabled={!employees.length}
            >
              <Download size={16} /> Export CSV
            </button>
          </div>
          <div className="table-toolbar">
            <div className="search-box">
              <Search size={17} />
              <input
                placeholder="Search name, email, department or ID..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
              />
            </div>
            {selected.length > 0 && (
              <button
                className="btn btn-danger-outline"
                onClick={deleteSelected}
              >
                <Trash2 size={15} /> Delete selected ({selected.length})
              </button>
            )}
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>
                    <input
                      type="checkbox"
                      aria-label="Select all visible"
                      checked={
                        filtered.length > 0 &&
                        filtered.every((e) => selected.includes(e.id))
                      }
                      onChange={toggleAll}
                    />
                  </th>
                  <th>EMPLOYEE</th>
                  <th>EMAIL</th>
                  <th>DEPARTMENT</th>
                  <th>SALARY</th>
                  <th className="align-right">ACTIONS</th>
                </tr>
              </thead>
              <tbody>
                {loading ? (
                  <tr>
                    <td colSpan="6" className="empty-state">
                      Loading employee records...
                    </td>
                  </tr>
                ) : filtered.length === 0 ? (
                  <tr>
                    <td colSpan="6" className="empty-state">
                      <div className="empty-icon">
                        <Users size={22} />
                      </div>
                      <strong>
                        {search
                          ? "No matching records"
                          : "No employee records yet"}
                      </strong>
                      <span>
                        {search
                          ? "Try another search term."
                          : "Add your first employee using the form above."}
                      </span>
                    </td>
                  </tr>
                ) : (
                  filtered.map((employee) => (
                    <tr key={employee.id}>
                      <td>
                        <input
                          type="checkbox"
                          checked={selected.includes(employee.id)}
                          onChange={() => toggleSelected(employee.id)}
                        />
                      </td>
                      <td>
                        <div className="employee-cell">
                          <div className="avatar">
                            {employee.name?.trim()?.charAt(0)?.toUpperCase() ||
                              "?"}
                          </div>
                          <div>
                            <strong>{employee.name}</strong>
                            <small>ID: {employee.id}</small>
                          </div>
                        </div>
                      </td>
                      <td>{employee.email}</td>
                      <td>
                        <span className="department-tag">
                          {employee.department}
                        </span>
                      </td>
                      <td className="salary">
                        ₹{Number(employee.salary).toLocaleString("en-IN")}
                      </td>
                      <td>
                        <div className="row-actions">
                          <button
                            className="icon-btn"
                            title="Edit"
                            onClick={() => startEdit(employee)}
                          >
                            <Pencil size={16} />
                          </button>
                          <button
                            className="icon-btn danger-icon"
                            title="Delete"
                            onClick={() => deleteEmployee(employee.id)}
                          >
                            <Trash2 size={16} />
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
          <div className="table-footer">
            Showing {filtered.length} of {employees.length} records
          </div>
        </section>
        <footer>
          DataPilot <span>·</span> Bulk employee management
        </footer>
      </main>
    </div>
  );
}

function EmployeeFields({ value, onChange }) {
  return (
    <div className="fields-grid">
      <label>
        Full name
        <input
          value={value.name}
          onChange={(e) => onChange("name", e.target.value)}
          placeholder="e.g. Rahul Sharma"
        />
      </label>
      <label>
        Email address
        <input
          type="email"
          value={value.email}
          onChange={(e) => onChange("email", e.target.value)}
          placeholder="name@company.com"
        />
      </label>
      <label>
        Department
        <input
          value={value.department}
          onChange={(e) => onChange("department", e.target.value)}
          placeholder="e.g. Engineering"
        />
      </label>
      <label>
        Salary (INR)
        <input
          type="number"
          min="0.01"
          step="0.01"
          value={value.salary}
          onChange={(e) => onChange("salary", e.target.value)}
          placeholder="e.g. 50000"
        />
      </label>
    </div>
  );
}

export default App;

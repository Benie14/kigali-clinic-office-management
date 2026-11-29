import Button from "./Button";
import { useEffect, useState } from "react";
import axios from "axios";

export default function Office() {
  const [name, setName] = useState("");
  const [offNumber, setOffNumber] = useState("");
  const [offices, setOffices] = useState([]);
  const [searchTerm, setSearchTerm] = useState("");

  async function fetchOffices() {
    try {
      const response = await axios.get("http://localhost:8080/api/offices");
      setOffices(Array.isArray(response.data) ? response.data : []);
    } catch (error) {
      console.error("Error fetching offices:", error);
    }
  }

  useEffect(() => {
    fetchOffices();
  }, []);

  async function saveOffice() {
    try {
      const response = await axios.post("http://localhost:8080/api/offices/save", {
        name: name,
        officeNumber: offNumber,
      });

      if (response.status === 200 || response.status === 201) {
        alert("Office saved successfully");
        setName("");
        setOffNumber("");
        fetchOffices();
      } else {
        alert("Error saving office");
      }
    } catch (error) {
      console.error("Error saving office:", error);
      alert("Error saving office");
    }
  }

  async function deleteOffice(targetOffNumber) {
    const numberToDelete =
      typeof targetOffNumber === "string" || typeof targetOffNumber === "number"
        ? targetOffNumber
        : offNumber;

    try {
      const response = await axios.delete(
        `http://localhost:8080/api/offices/${numberToDelete}`
      );

      if (response.status === 200 || response.status === 204) {
        alert("Office deleted successfully");
        fetchOffices();
      }
    } catch (error) {
      console.error("Error deleting office:", error);
      alert("Error deleting office");
    }
  }

  const filteredOffices = offices.filter((office) => {
    const query = String(searchTerm || "").toLowerCase();
    const officeNumber = String(office.officeNumber ?? "").toLowerCase();
    const officeName = String(office.name ?? "").toLowerCase();
    return officeNumber.includes(query) || officeName.includes(query);
  });

  return (
    <div
      style={{
        display: "flex",
        flexDirection: "column",
        alignItems: "center",
        gap: "12px",
        marginTop: "40px",
        padding: "0 20px",
      }}
    >
      <h1>Office</h1>

      <div style={{ display: "flex", flexDirection: "column", gap: "8px" }}>
        <div>
          <label>Office Number</label>{" "}
          <input
            type="text"
            value={offNumber}
            onChange={(e) => setOffNumber(e.target.value)}
          />
        </div>

        <div>
          <label>Office Name</label>{" "}
          <input
            type="text"
            value={name}
            onChange={(e) => setName(e.target.value)}
          />
        </div>
      </div>

      <div style={{ display: "flex", gap: "10px", marginTop: "6px" }}>
        <Button buttonLabel="Save" action={saveOffice} />
        <Button buttonLabel="Delete" action={() => deleteOffice()} />
      </div>

      <input
        type="text"
        placeholder="Search by office name or office number..."
        value={searchTerm}
        onChange={(e) => setSearchTerm(e.target.value)}
        style={{
          marginTop: "20px",
          padding: "8px 12px",
          width: "100%",
          maxWidth: "360px",
        }}
      />

      <table
        border="1"
        cellPadding="10"
        style={{
          borderCollapse: "collapse",
          width: "100%",
          maxWidth: "650px",
          textAlign: "left",
        }}
      >
        <thead>
          <tr>
            <th>Office Number</th>
            <th>Office Name</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {filteredOffices.length > 0 ? (
            filteredOffices.map((office, index) => (
              <tr key={office.id || office.officeNumber || index}>
                <td>{office.officeNumber}</td>
                <td>{office.name}</td>
                <td>
                  <div style={{ display: "flex", gap: "8px" }}>
                    <Button buttonLabel="Update" action={() => {}} />
                    <Button
                      buttonLabel="Delete"
                      action={() => deleteOffice(office.officeNumber)}
                    />
                  </div>
                </td>
              </tr>
            ))
          ) : (
            <tr>
              <td colSpan="3" style={{ textAlign: "center" }}>
                No offices found
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}
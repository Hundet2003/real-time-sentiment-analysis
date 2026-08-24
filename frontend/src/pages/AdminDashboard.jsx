import React, { useEffect, useState } from "react";
import api from "../services/api";
import {
    Users, UserCheck, UserX, Search, LogOut,
    Mail, Phone, ShieldCheck, Trash2, Ban, CheckCircle2, Inbox
} from "lucide-react";

function AdminDashboard() {

    useEffect(() => {
        document.title = "Admin Dashboard";
    }, []);

    const [clients, setClients] = useState([]);
    const [search, setSearch] = useState("");

    const filteredClients = clients.filter(client =>
        client.username.toLowerCase().includes(search.toLowerCase()) ||
        client.email.toLowerCase().includes(search.toLowerCase()) ||
        client.userId.toLowerCase().includes(search.toLowerCase())
    );

    const totalClients = clients.length;
    const activeClients = clients.filter(c => c.active).length;
    const disabledClients = clients.filter(c => !c.active).length;

    const loadClients = async () => {
        try {
            const res = await api.get("/admin/clients");
            setClients(res.data);
        } catch (e) {
            console.error(e);
        }
    };

    useEffect(() => {
        loadClients();
    }, []);

    const deleteClient = async (id) => {

        if (!window.confirm("Delete this client?")) return;

        await api.delete(`/admin/clients/${id}`);

        loadClients();
    };

    const disableClient = async (id) => {

        try {
            await api.put(`/admin/clients/${id}/disable`);
            loadClients();
        } catch (e) {
            alert(e.response?.data?.message || "Error");
        }
    };

    const enableClient = async (id) => {

        try {
            await api.put(`/admin/clients/${id}/enable`);
            loadClients();
        } catch (e) {
            alert(e.response?.data?.message || "Error");
        }
    };

    const logout = () => {
        localStorage.clear();
        window.location.href = "/";
    };

    return (
        <div className="min-h-screen bg-slate-50/50 p-6 font-sans text-slate-800 selection:bg-blue-100">
            <div className="max-w-7xl mx-auto space-y-6">

                {/* Header */}
                <header className="flex flex-col lg:flex-row justify-between items-start lg:items-end gap-4 mb-8">
                    <div>
                        <div className="flex items-center gap-3">
                            <div className="bg-indigo-50 p-3 rounded-xl text-indigo-600">
                                <ShieldCheck size={26} />
                            </div>
                            <div>
                                <h1 className="text-3xl font-extrabold tracking-tight text-slate-900">
                                    Admin Control Center
                                </h1>
                                <p className="text-slate-500 mt-1 font-medium">
                                    Manage clients, accounts and system activity
                                </p>
                            </div>
                        </div>
                        <p className="text-sm text-slate-400 mt-2 ml-1">
                            Welcome back, {localStorage.getItem("username")}
                        </p>
                    </div>

                    <button
                        onClick={logout}
                        className="flex items-center gap-2 bg-red-600 text-white px-5 py-2.5 rounded-lg text-sm font-semibold hover:bg-red-700 active:scale-95 transition-all shadow-sm"
                    >
                        <LogOut size={16} /> Logout
                    </button>
                </header>

                {/* KPI Cards */}
                <div className="grid grid-cols-1 md:grid-cols-3 gap-5">
                    <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-[0_4px_20px_-4px_rgba(0,0,0,0.05)] hover:-translate-y-1 transition-all duration-300 flex items-center justify-between group">
                        <div>
                            <p className="text-sm text-slate-500 font-semibold uppercase tracking-wider">Total Clients</p>
                            <h3 className="text-3xl font-extrabold mt-1 text-slate-800">{totalClients}</h3>
                        </div>
                        <div className="bg-blue-50 p-4 rounded-xl text-blue-600 group-hover:scale-110 transition-transform duration-300">
                            <Users size={26} />
                        </div>
                    </div>

                    <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-[0_4px_20px_-4px_rgba(0,0,0,0.05)] hover:-translate-y-1 transition-all duration-300 flex items-center justify-between group">
                        <div>
                            <p className="text-sm text-slate-500 font-semibold uppercase tracking-wider">Active</p>
                            <h3 className="text-3xl font-extrabold mt-1 text-emerald-600">{activeClients}</h3>
                        </div>
                        <div className="bg-emerald-50 p-4 rounded-xl text-emerald-600 group-hover:scale-110 transition-transform duration-300">
                            <UserCheck size={26} />
                        </div>
                    </div>

                    <div className="bg-white p-6 rounded-2xl border border-slate-100 shadow-[0_4px_20px_-4px_rgba(0,0,0,0.05)] hover:-translate-y-1 transition-all duration-300 flex items-center justify-between group">
                        <div>
                            <p className="text-sm text-slate-500 font-semibold uppercase tracking-wider">Disabled</p>
                            <h3 className="text-3xl font-extrabold mt-1 text-red-600">{disabledClients}</h3>
                        </div>
                        <div className="bg-red-50 p-4 rounded-xl text-red-600 group-hover:scale-110 transition-transform duration-300">
                            <UserX size={26} />
                        </div>
                    </div>
                </div>

                {/* Clients table */}
                <div className="bg-white rounded-2xl border border-slate-100 shadow-[0_4px_20px_-4px_rgba(0,0,0,0.05)] overflow-hidden">

                    <div className="p-6 border-b border-slate-100 flex flex-col sm:flex-row justify-between sm:items-center gap-4 bg-white">
                        <h3 className="text-lg font-bold text-slate-800 flex items-center gap-2">
                            <Users size={20} className="text-blue-500" /> Clients
                        </h3>

                        <div className="flex items-center gap-2 bg-slate-50 px-4 py-2 rounded-xl border border-slate-200 focus-within:ring-2 focus-within:ring-blue-100 focus-within:border-blue-400 transition-all w-full sm:w-72">
                            <Search size={16} className="text-slate-400" />
                            <input
                                type="text"
                                placeholder="Search clients..."
                                value={search}
                                onChange={(e) => setSearch(e.target.value)}
                                className="bg-transparent border-0 outline-none text-sm text-slate-600 w-full"
                            />
                        </div>
                    </div>

                    <div className="overflow-y-auto max-h-[500px]">
                        <table className="w-full text-sm text-left">
                            <thead className="bg-slate-50/80 text-slate-500 font-semibold sticky top-0 z-10 backdrop-blur-sm border-b border-slate-100 uppercase tracking-wider text-[11px]">
                                <tr>
                                    <th className="px-6 py-4">Client ID</th>
                                    <th className="px-6 py-4">Name</th>
                                    <th className="px-6 py-4">Email</th>
                                    <th className="px-6 py-4">Mobile</th>
                                    <th className="px-6 py-4">Status</th>
                                    <th className="px-6 py-4">Actions</th>
                                </tr>
                            </thead>

                            <tbody className="divide-y divide-slate-100">
                                {filteredClients.length === 0 ? (
                                    <tr>
                                        <td colSpan="6" className="px-6 py-20 text-center text-slate-400 bg-slate-50/30">
                                            <Inbox size={40} className="mx-auto mb-3 opacity-40" />
                                            <span className="font-medium">No clients found.</span>
                                        </td>
                                    </tr>
                                ) : (
                                    filteredClients.map(client => (
                                        <tr key={client.id} className="hover:bg-blue-50/30 transition-colors group">
                                            <td className="px-6 py-5">
                                                <span className="bg-indigo-50 text-indigo-600 font-bold px-3 py-1.5 rounded-full text-xs">
                                                    {client.userId}
                                                </span>
                                            </td>
                                            <td className="px-6 py-5 font-semibold text-slate-700">
                                                {client.username}
                                            </td>
                                            <td className="px-6 py-5">
                                                <a
                                                    href={`mailto:${client.email}`}
                                                    className="flex items-center gap-1.5 text-blue-600 font-medium hover:underline"
                                                >
                                                    <Mail size={14} /> {client.email}
                                                </a>
                                            </td>
                                            <td className="px-6 py-5 text-slate-500">
                                                <span className="flex items-center gap-1.5">
                                                    <Phone size={14} /> {client.mobileNumber}
                                                </span>
                                            </td>
                                            <td className="px-6 py-5">
                                                <span className={`px-3 py-1.5 rounded-full text-xs font-bold border shadow-sm ${
                                                    client.active
                                                        ? "bg-emerald-50 text-emerald-700 border-emerald-100"
                                                        : "bg-red-50 text-red-700 border-red-100"
                                                }`}>
                                                    {client.active ? "Active" : "Disabled"}
                                                </span>
                                            </td>
                                            <td className="px-6 py-5 whitespace-nowrap">
                                                <div className="flex items-center gap-2">
                                                    {client.active ? (
                                                        <button
                                                            onClick={() => disableClient(client.id)}
                                                            className="flex items-center gap-1 bg-amber-50 text-amber-700 border border-amber-100 px-3 py-1.5 rounded-lg text-xs font-bold hover:bg-amber-100 active:scale-95 transition-all"
                                                        >
                                                            <Ban size={13} /> Disable
                                                        </button>
                                                    ) : (
                                                        <button
                                                            onClick={() => enableClient(client.id)}
                                                            className="flex items-center gap-1 bg-emerald-50 text-emerald-700 border border-emerald-100 px-3 py-1.5 rounded-lg text-xs font-bold hover:bg-emerald-100 active:scale-95 transition-all"
                                                        >
                                                            <CheckCircle2 size={13} /> Enable
                                                        </button>
                                                    )}

                                                    <button
                                                        onClick={() => deleteClient(client.id)}
                                                        className="flex items-center gap-1 bg-red-50 text-red-700 border border-red-100 px-3 py-1.5 rounded-lg text-xs font-bold hover:bg-red-100 active:scale-95 transition-all"
                                                    >
                                                        <Trash2 size={13} /> Delete
                                                    </button>
                                                </div>
                                            </td>
                                        </tr>
                                    ))
                                )}
                            </tbody>
                        </table>
                    </div>
                </div>

                <footer className="text-center text-slate-400 py-6">
                    © 2026 Real-Time Sentiment Analysis Dashboard
                </footer>

            </div>
        </div>
    );
}

export default AdminDashboard;

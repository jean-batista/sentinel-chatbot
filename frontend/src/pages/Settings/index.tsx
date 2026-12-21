import React, { useState } from "react";
import { Link } from "react-router-dom";
import {
  ArrowLeft,
  Calendar,
  CheckCircle2,
  Eye,
  EyeOff,
  Lock,
  Mail,
  ShieldAlert,
  Trash2,
  User,
} from "lucide-react";

/**
 * Página de Configurações do Usuário (/settings).
 * Alinhada com os endpoints do UserService:
 * - Perfil: firstName, lastName, birthDate
 * - E-mail de acesso (Username): username (gera novo JWT no backend)
 * - Senha: oldPassword, newPassword
 * - Zona de Perigo: desativação lógica (active = false)
 */
export const Settings = () => {
  // Dados iniciais mockados (virão do AuthContext / GET /api/users/me na Fase 3)
  const [profile, setProfile] = useState({
    firstName: "Jean",
    lastName: "Batista",
    birthDate: "2000-01-01",
  });

  const [username, setUsername] = useState("jean@exemplo.com");

  const [passwords, setPasswords] = useState({
    oldPassword: "",
    newPassword: "",
    confirmNewPassword: "",
  });

  const [showOldPassword, setShowOldPassword] = useState(false);
  const [showNewPassword, setShowNewPassword] = useState(false);
  const [feedback, setFeedback] = useState<{
    type: "success" | "error";
    message: string;
  } | null>(null);
  const [showDeactivateConfirm, setShowDeactivateConfirm] = useState(false);

  const showTempFeedback = (type: "success" | "error", message: string) => {
    setFeedback({ type, message });
    setTimeout(() => setFeedback(null), 3500);
  };

  const handleProfileSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    showTempFeedback("success", "Perfil atualizado com sucesso (mock).");
  };

  const handleUsernameSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!username.trim()) {
      showTempFeedback("error", "Informe um e-mail válido.");
      return;
    }
    showTempFeedback(
      "success",
      "E-mail de acesso atualizado. Um novo token JWT será emitido na Fase 3.",
    );
  };

  const handlePasswordSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (passwords.newPassword.length < 8) {
      showTempFeedback("error", "A nova senha deve ter no mínimo 8 caracteres.");
      return;
    }
    if (passwords.newPassword !== passwords.confirmNewPassword) {
      showTempFeedback("error", "As novas senhas não coincidem.");
      return;
    }
    if (passwords.oldPassword === passwords.newPassword) {
      showTempFeedback(
        "error",
        "A nova senha não pode ser igual à senha atual.",
      );
      return;
    }
    setPasswords({ oldPassword: "", newPassword: "", confirmNewPassword: "" });
    showTempFeedback("success", "Senha atualizada com sucesso (mock).");
  };

  const handleDeactivateAccount = () => {
    setShowDeactivateConfirm(false);
    showTempFeedback(
      "error",
      "Conta marcada para desativação (active: false). Na Fase 3 redirecionará para /login.",
    );
  };

  return (
    <div className="flex h-full w-full flex-col overflow-y-auto bg-neutral-950">
      {/* Cabeçalho superior */}
      <header className="sticky top-0 z-20 border-b border-white/5 bg-neutral-950/80 px-6 py-4 backdrop-blur-md">
        <div className="mx-auto flex max-w-4xl items-center justify-between">
          <Link to="/chat" className="flex items-center gap-2">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-cyan-500 shadow-[0_0_15px_rgba(6,182,212,0.4)]">
              <span className="text-lg font-bold text-black">S</span>
            </div>
            <span className="text-lg font-bold uppercase tracking-tight">
              Sentinel
            </span>
          </Link>

          <Link
            to="/chat"
            className="flex items-center gap-2 rounded-xl border border-neutral-800 px-4 py-2 text-sm font-medium text-neutral-300 transition hover:border-cyan-500/50 hover:text-white"
          >
            <ArrowLeft className="h-4 w-4" />
            Voltar ao Terminal
          </Link>
        </div>
      </header>

      {/* Conteúdo principal */}
      <main className="mx-auto w-full max-w-4xl flex-1 px-6 py-10">
        <div className="mb-10">
          <h1 className="mb-2 text-3xl font-bold tracking-tight">
            Configurações
          </h1>
          <p className="text-sm text-neutral-400">
            Gerencie sua identidade, credenciais de acesso e protocolos de
            segurança.
          </p>
        </div>

        {/* Alerta de feedback */}
        {feedback && (
          <div
            className={`mb-8 flex items-center gap-3 rounded-2xl border p-4 text-sm ${
              feedback.type === "success"
                ? "border-emerald-500/30 bg-emerald-500/10 text-emerald-400"
                : "border-red-500/30 bg-red-500/10 text-red-400"
            }`}
          >
            {feedback.type === "success" ? (
              <CheckCircle2 className="h-5 w-5 shrink-0" />
            ) : (
              <ShieldAlert className="h-5 w-5 shrink-0" />
            )}
            <span>{feedback.message}</span>
          </div>
        )}

        <div className="space-y-8 pb-16">
          {/* 1. Informações do Usuário */}
          <section className="rounded-3xl border border-white/5 bg-neutral-900/60 p-8 backdrop-blur-md">
            <h2 className="mb-6 flex items-center gap-2.5 text-xl font-bold">
              <User className="h-5 w-5 text-cyan-500" />
              Informações do Usuário
            </h2>

            <form onSubmit={handleProfileSubmit} className="space-y-6">
              <div className="grid grid-cols-1 gap-6 md:grid-cols-2">
                <div>
                  <label
                    htmlFor="firstName"
                    className="mb-2 block text-[10px] font-bold uppercase tracking-widest text-neutral-400"
                  >
                    Primeiro Nome
                  </label>
                  <input
                    id="firstName"
                    type="text"
                    required
                    value={profile.firstName}
                    onChange={(e) =>
                      setProfile((prev) => ({
                        ...prev,
                        firstName: e.target.value,
                      }))
                    }
                    className="w-full rounded-xl border border-neutral-800 bg-neutral-950/70 px-4 py-3 text-sm text-neutral-200 transition focus:border-cyan-500 focus:outline-none focus:ring-1 focus:ring-cyan-500"
                  />
                </div>

                <div>
                  <label
                    htmlFor="lastName"
                    className="mb-2 block text-[10px] font-bold uppercase tracking-widest text-neutral-400"
                  >
                    Sobrenome
                  </label>
                  <input
                    id="lastName"
                    type="text"
                    required
                    value={profile.lastName}
                    onChange={(e) =>
                      setProfile((prev) => ({
                        ...prev,
                        lastName: e.target.value,
                      }))
                    }
                    className="w-full rounded-xl border border-neutral-800 bg-neutral-950/70 px-4 py-3 text-sm text-neutral-200 transition focus:border-cyan-500 focus:outline-none focus:ring-1 focus:ring-cyan-500"
                  />
                </div>

                <div className="md:col-span-2">
                  <label
                    htmlFor="birthDate"
                    className="mb-2 block text-[10px] font-bold uppercase tracking-widest text-neutral-400"
                  >
                    Data de Nascimento
                  </label>
                  <div className="relative max-w-sm">
                    <Calendar className="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-neutral-500" />
                    <input
                      id="birthDate"
                      type="date"
                      required
                      value={profile.birthDate}
                      onChange={(e) =>
                        setProfile((prev) => ({
                          ...prev,
                          birthDate: e.target.value,
                        }))
                      }
                      className="w-full rounded-xl border border-neutral-800 bg-neutral-950/70 py-3 pl-10 pr-4 text-sm text-neutral-200 transition [color-scheme:dark] focus:border-cyan-500 focus:outline-none focus:ring-1 focus:ring-cyan-500"
                    />
                  </div>
                </div>
              </div>

              <button
                type="submit"
                className="cursor-pointer rounded-xl bg-cyan-600 px-8 py-3 text-sm font-bold text-white shadow-[0_0_15px_rgba(6,182,212,0.25)] transition hover:bg-cyan-500"
              >
                Atualizar Perfil
              </button>
            </form>
          </section>

          {/* 2. E-mail de Acesso (Username) */}
          <section className="rounded-3xl border border-white/5 bg-neutral-900/60 p-8 backdrop-blur-md">
            <h2 className="mb-2 flex items-center gap-2.5 text-xl font-bold">
              <Mail className="h-5 w-5 text-cyan-500" />
              E-mail de Acesso
            </h2>
            <p className="mb-6 text-sm text-neutral-400">
              Ao alterar seu e-mail, um novo token de autenticação será gerado
              automaticamente.
            </p>

            <form
              onSubmit={handleUsernameSubmit}
              className="flex flex-col gap-4 sm:flex-row sm:items-end"
            >
              <div className="flex-1">
                <label
                  htmlFor="username"
                  className="mb-2 block text-[10px] font-bold uppercase tracking-widest text-neutral-400"
                >
                  E-mail (Username)
                </label>
                <input
                  id="username"
                  type="email"
                  required
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                  className="w-full rounded-xl border border-neutral-800 bg-neutral-950/70 px-4 py-3 text-sm text-neutral-200 transition focus:border-cyan-500 focus:outline-none focus:ring-1 focus:ring-cyan-500"
                />
              </div>

              <button
                type="submit"
                className="cursor-pointer rounded-xl border border-cyan-500/40 px-6 py-3 text-sm font-bold text-cyan-400 transition hover:bg-cyan-500/10"
              >
                Alterar E-mail
              </button>
            </form>
          </section>

          {/* 3. Segurança da Conta (Senha) */}
          <section className="rounded-3xl border border-white/5 bg-neutral-900/60 p-8 backdrop-blur-md">
            <h2 className="mb-6 flex items-center gap-2.5 text-xl font-bold">
              <Lock className="h-5 w-5 text-cyan-500" />
              Segurança da Conta
            </h2>

            <form
              onSubmit={handlePasswordSubmit}
              className="max-w-md space-y-4"
            >
              <div>
                <label
                  htmlFor="oldPassword"
                  className="mb-2 block text-[10px] font-bold uppercase tracking-widest text-neutral-400"
                >
                  Senha Atual
                </label>
                <div className="relative">
                  <input
                    id="oldPassword"
                    type={showOldPassword ? "text" : "password"}
                    required
                    value={passwords.oldPassword}
                    onChange={(e) =>
                      setPasswords((prev) => ({
                        ...prev,
                        oldPassword: e.target.value,
                      }))
                    }
                    placeholder="••••••••"
                    className="w-full rounded-xl border border-neutral-800 bg-neutral-950/70 px-4 py-3 pr-10 text-sm text-neutral-200 transition focus:border-cyan-500 focus:outline-none focus:ring-1 focus:ring-cyan-500"
                  />
                  <button
                    type="button"
                    onClick={() => setShowOldPassword(!showOldPassword)}
                    className="absolute right-3 top-1/2 -translate-y-1/2 text-neutral-500 hover:text-cyan-400"
                    aria-label="Mostrar ou ocultar senha atual"
                  >
                    {showOldPassword ? (
                      <EyeOff className="h-4 w-4" />
                    ) : (
                      <Eye className="h-4 w-4" />
                    )}
                  </button>
                </div>
              </div>

              <div>
                <label
                  htmlFor="newPassword"
                  className="mb-2 block text-[10px] font-bold uppercase tracking-widest text-neutral-400"
                >
                  Nova Senha
                </label>
                <div className="relative">
                  <input
                    id="newPassword"
                    type={showNewPassword ? "text" : "password"}
                    required
                    minLength={8}
                    value={passwords.newPassword}
                    onChange={(e) =>
                      setPasswords((prev) => ({
                        ...prev,
                        newPassword: e.target.value,
                      }))
                    }
                    placeholder="Mínimo 8 caracteres"
                    className="w-full rounded-xl border border-neutral-800 bg-neutral-950/70 px-4 py-3 pr-10 text-sm text-neutral-200 transition focus:border-cyan-500 focus:outline-none focus:ring-1 focus:ring-cyan-500"
                  />
                  <button
                    type="button"
                    onClick={() => setShowNewPassword(!showNewPassword)}
                    className="absolute right-3 top-1/2 -translate-y-1/2 text-neutral-500 hover:text-cyan-400"
                    aria-label="Mostrar ou ocultar nova senha"
                  >
                    {showNewPassword ? (
                      <EyeOff className="h-4 w-4" />
                    ) : (
                      <Eye className="h-4 w-4" />
                    )}
                  </button>
                </div>
              </div>

              <div>
                <label
                  htmlFor="confirmNewPassword"
                  className="mb-2 block text-[10px] font-bold uppercase tracking-widest text-neutral-400"
                >
                  Confirmar Nova Senha
                </label>
                <input
                  id="confirmNewPassword"
                  type="password"
                  required
                  minLength={8}
                  value={passwords.confirmNewPassword}
                  onChange={(e) =>
                    setPasswords((prev) => ({
                      ...prev,
                      confirmNewPassword: e.target.value,
                    }))
                  }
                  placeholder="Repita a nova senha"
                  className="w-full rounded-xl border border-neutral-800 bg-neutral-950/70 px-4 py-3 text-sm text-neutral-200 transition focus:border-cyan-500 focus:outline-none focus:ring-1 focus:ring-cyan-500"
                />
              </div>

              <button
                type="submit"
                className="cursor-pointer rounded-xl border border-cyan-500/40 px-6 py-2.5 text-sm font-bold text-cyan-400 transition hover:bg-cyan-500/10"
              >
                Atualizar Senha
              </button>
            </form>
          </section>

          {/* 4. Zona de Perigo (Soft Delete) */}
          <section className="rounded-3xl border border-red-900/40 bg-red-950/10 p-8">
            <h2 className="mb-2 flex items-center gap-2.5 text-xl font-bold text-red-500">
              <Trash2 className="h-5 w-5" />
              Zona de Perigo
            </h2>
            <p className="mb-6 text-sm text-neutral-400">
              Ao desativar sua conta, suas mensagens permanecerão criptografadas
              (BlackBox), mas você perderá o acesso ao terminal.
            </p>

            <div className="flex flex-col gap-4 rounded-2xl border border-red-900/30 bg-red-950/20 p-5 sm:flex-row sm:items-center sm:justify-between">
              <div>
                <p className="font-bold text-red-400">Status da Conta: Ativa</p>
                <p className="text-[10px] font-bold uppercase tracking-widest text-red-400/60">
                  Protocolo active: true
                </p>
              </div>

              {!showDeactivateConfirm ? (
                <button
                  type="button"
                  onClick={() => setShowDeactivateConfirm(true)}
                  className="cursor-pointer rounded-xl bg-red-600 px-6 py-2.5 text-sm font-bold text-white transition hover:bg-red-500"
                >
                  Desativar Conta
                </button>
              ) : (
                <div className="flex items-center gap-2">
                  <button
                    type="button"
                    onClick={() => setShowDeactivateConfirm(false)}
                    className="cursor-pointer rounded-xl border border-neutral-700 px-4 py-2 text-xs font-bold text-neutral-300 transition hover:bg-white/5"
                  >
                    Cancelar
                  </button>
                  <button
                    type="button"
                    onClick={handleDeactivateAccount}
                    className="cursor-pointer rounded-xl bg-red-600 px-4 py-2 text-xs font-bold text-white transition hover:bg-red-500"
                  >
                    Confirmar Desativação
                  </button>
                </div>
              )}
            </div>
          </section>
        </div>
      </main>
    </div>
  );
};
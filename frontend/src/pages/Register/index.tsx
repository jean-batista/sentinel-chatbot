import React, { useState } from "react";
import { Link } from "react-router-dom";
import {
  User,
  Mail,
  Lock,
  Calendar,
  Eye,
  EyeOff,
  ShieldCheck,
  ArrowRight,
  AlertCircle,
} from "lucide-react";

/**
 * Página de Cadastro (Sign Up) do Sentinel.
 * Alinhada com o contrato do Backend (UserInfoRequestDto):
 * - firstName
 * - lastName
 * - birthDate (Validação legal: 18 a 120 anos)
 * - username (E-mail)
 * - password (Mínimo 8 caracteres)
 */
export const Register = () => {
  // Estado para armazenar os dados do formulário
  const [formData, setFormData] = useState({
    firstName: "",
    lastName: "",
    birthDate: "",
    username: "",
    password: "",
    confirmPassword: "",
  });

  // Controle de visibilidade das senhas
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);

  // Estado simples de feedback visual (na Fase 3 substituiremos pelo Zod + API)
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
    if (error) setError(null);
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);

    // Validação rápida apenas para feedback visual no protótipo UI-First
    if (formData.password !== formData.confirmPassword) {
      setError("As palavras-passe não coincidem.");
      return;
    }

    if (formData.password.length < 8) {
      setError("A palavra-passe deve ter no mínimo 8 caracteres.");
      return;
    }

    setIsLoading(true);
    // Simulação de envio (será substituído pelo fetch na Fase 3)
    setTimeout(() => {
      setIsLoading(false);
      console.log("Payload pronto para POST /api/auth/register:", {
        firstName: formData.firstName,
        lastName: formData.lastName,
        birthDate: formData.birthDate,
        username: formData.username,
        password: formData.password,
      });
    }, 800);
  };

  return (
    <div className="relative flex min-h-full flex-col justify-center overflow-hidden">
      {/* Efeitos de luz de fundo sutis para manter a identidade da Landing Page */}
      <div className="pointer-events-none absolute -top-40 -left-40 h-96 w-96 rounded-full bg-cyan-600/15 blur-[120px]" />
      <div className="pointer-events-none absolute -right-40 -bottom-40 h-96 w-96 rounded-full bg-cyan-500/10 blur-[120px]" />

      {/* Container Principal */}
      <main className="relative z-10 flex flex-1 items-center justify-center px-4 py-12">
        <div className="w-full max-w-lg bg-neutral-900/60 backdrop-blur-md border border-neutral-800 rounded-3xl p-8 md:p-10 shadow-2xl">
          {/* Cabeçalho do Card */}
          <div className="text-center mb-8">
            <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-cyan-500/10 border border-cyan-500/20 text-cyan-400 text-xs font-bold uppercase tracking-widest mb-4">
              <ShieldCheck className="w-3.5 h-3.5" />
              Acesso Seguro
            </div>
            <h1 className="text-3xl font-extrabold tracking-tight mb-2">
              Criar Conta
            </h1>
            <p className="text-neutral-400 text-sm">
              Inicie a sua sessão privada com criptografia AES-256 e IA local.
            </p>
          </div>

          {/* Alerta de erro visual */}
          {error && (
            <div className="mb-6 flex items-center gap-3 p-4 rounded-xl bg-red-500/10 border border-red-500/30 text-red-400 text-sm">
              <AlertCircle className="w-5 h-5 shrink-0" />
              <span>{error}</span>
            </div>
          )}

          {/* Formulário de Cadastro */}
          <form onSubmit={handleSubmit} className="space-y-5">
            {/* Nome e Sobrenome lado a lado */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label
                  htmlFor="firstName"
                  className="block text-xs font-semibold uppercase tracking-wider text-neutral-400 mb-2"
                >
                  Primeiro Nome
                </label>
                <div className="relative">
                  <User className="w-4 h-4 text-neutral-500 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                  <input
                    id="firstName"
                    name="firstName"
                    type="text"
                    required
                    value={formData.firstName}
                    onChange={handleChange}
                    placeholder="Jean"
                    className="w-full bg-neutral-950/70 border border-neutral-800 rounded-xl py-3 pl-10 pr-4 text-sm text-white placeholder-neutral-600 focus:outline-none focus:border-cyan-500 focus:ring-1 focus:ring-cyan-500/50 transition"
                  />
                </div>
              </div>

              <div>
                <label
                  htmlFor="lastName"
                  className="block text-xs font-semibold uppercase tracking-wider text-neutral-400 mb-2"
                >
                  Sobrenome
                </label>
                <div className="relative">
                  <User className="w-4 h-4 text-neutral-500 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                  <input
                    id="lastName"
                    name="lastName"
                    type="text"
                    required
                    value={formData.lastName}
                    onChange={handleChange}
                    placeholder="Batista"
                    className="w-full bg-neutral-950/70 border border-neutral-800 rounded-xl py-3 pl-10 pr-4 text-sm text-white placeholder-neutral-600 focus:outline-none focus:border-cyan-500 focus:ring-1 focus:ring-cyan-500/50 transition"
                  />
                </div>
              </div>
            </div>

            {/* Data de Nascimento (RN-U02: Maioridade) */}
            <div>
              <div className="flex items-center justify-between mb-2">
                <label
                  htmlFor="birthDate"
                  className="block text-xs font-semibold uppercase tracking-wider text-neutral-400"
                >
                  Data de Nascimento
                </label>
                <span className="text-[11px] text-neutral-500">
                  Mínimo 18 anos
                </span>
              </div>
              <div className="relative">
                <Calendar className="w-4 h-4 text-neutral-500 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                <input
                  id="birthDate"
                  name="birthDate"
                  type="date"
                  required
                  value={formData.birthDate}
                  onChange={handleChange}
                  className="w-full bg-neutral-950/70 border border-neutral-800 rounded-xl py-3 pl-10 pr-4 text-sm text-white placeholder-neutral-600 focus:outline-none focus:border-cyan-500 focus:ring-1 focus:ring-cyan-500/50 transition [color-scheme:dark]"
                />
              </div>
            </div>

            {/* E-mail (username no backend) */}
            <div>
              <label
                htmlFor="username"
                className="block text-xs font-semibold uppercase tracking-wider text-neutral-400 mb-2"
              >
                E-mail
              </label>
              <div className="relative">
                <Mail className="w-4 h-4 text-neutral-500 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                <input
                  id="username"
                  name="username"
                  type="email"
                  required
                  value={formData.username}
                  onChange={handleChange}
                  placeholder="seu@email.com"
                  className="w-full bg-neutral-950/70 border border-neutral-800 rounded-xl py-3 pl-10 pr-4 text-sm text-white placeholder-neutral-600 focus:outline-none focus:border-cyan-500 focus:ring-1 focus:ring-cyan-500/50 transition"
                />
              </div>
            </div>

            {/* Palavra-passe */}
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label
                  htmlFor="password"
                  className="block text-xs font-semibold uppercase tracking-wider text-neutral-400 mb-2"
                >
                  Senha
                </label>
                <div className="relative">
                  <Lock className="w-4 h-4 text-neutral-500 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                  <input
                    id="password"
                    name="password"
                    type={showPassword ? "text" : "password"}
                    required
                    minLength={8}
                    value={formData.password}
                    onChange={handleChange}
                    placeholder="Mín. 8 caracteres"
                    className="w-full bg-neutral-950/70 border border-neutral-800 rounded-xl py-3 pl-10 pr-10 text-sm text-white placeholder-neutral-600 focus:outline-none focus:border-cyan-500 focus:ring-1 focus:ring-cyan-500/50 transition"
                  />
                  <button
                    type="button"
                    onClick={() => setShowPassword(!showPassword)}
                    className="absolute right-3 top-1/2 -translate-y-1/2 text-neutral-500 hover:text-cyan-400 transition"
                    aria-label="Mostrar ou ocultar senha"
                  >
                    {showPassword ? (
                      <EyeOff className="w-4 h-4" />
                    ) : (
                      <Eye className="w-4 h-4" />
                    )}
                  </button>
                </div>
              </div>

              <div>
                <label
                  htmlFor="confirmPassword"
                  className="block text-xs font-semibold uppercase tracking-wider text-neutral-400 mb-2"
                >
                  Confirmar Senha
                </label>
                <div className="relative">
                  <Lock className="w-4 h-4 text-neutral-500 absolute left-3.5 top-1/2 -translate-y-1/2 pointer-events-none" />
                  <input
                    id="confirmPassword"
                    name="confirmPassword"
                    type={showConfirmPassword ? "text" : "password"}
                    required
                    minLength={8}
                    value={formData.confirmPassword}
                    onChange={handleChange}
                    placeholder="Repita a senha"
                    className="w-full bg-neutral-950/70 border border-neutral-800 rounded-xl py-3 pl-10 pr-10 text-sm text-white placeholder-neutral-600 focus:outline-none focus:border-cyan-500 focus:ring-1 focus:ring-cyan-500/50 transition"
                  />
                  <button
                    type="button"
                    onClick={() =>
                      setShowConfirmPassword(!showConfirmPassword)
                    }
                    className="absolute right-3 top-1/2 -translate-y-1/2 text-neutral-500 hover:text-cyan-400 transition"
                    aria-label="Mostrar ou ocultar confirmação de senha"
                  >
                    {showConfirmPassword ? (
                      <EyeOff className="w-4 h-4" />
                    ) : (
                      <Eye className="w-4 h-4" />
                    )}
                  </button>
                </div>
              </div>
            </div>

            {/* Botão de Submit */}
            <button
              type="submit"
              disabled={isLoading}
              className="w-full mt-2 bg-cyan-600 hover:bg-cyan-500 disabled:bg-cyan-800 disabled:cursor-not-allowed text-white font-bold py-3.5 px-6 rounded-xl transition-all flex items-center justify-center gap-2 shadow-[0_0_20px_rgba(6,182,212,0.25)] hover:shadow-[0_0_25px_rgba(6,182,212,0.4)] cursor-pointer"
            >
              {isLoading ? (
                <>
                  <span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />
                  Criando conta...
                </>
              ) : (
                <>
                  Criar Conta
                  <ArrowRight className="w-4 h-4" />
                </>
              )}
            </button>
          </form>

          {/* Rodapé do Card: Link para Login */}
          <p className="mt-8 text-center text-sm text-neutral-400">
            Já possui uma conta?{" "}
            <Link
              to="/login"
              className="text-cyan-400 hover:text-cyan-300 font-semibold transition"
            >
              Fazer Login
            </Link>
          </p>
        </div>
      </main>
    </div>
  );
};
import React, { useState } from 'react';
import { Server, Database, Cpu, ShieldCheck, ArrowRight, Layers } from 'lucide-react';

const FLOW_STEPS = [
  {
    id: 'react',
    title: '1. React UI (Port 5173)',
    role: 'Presentation Layer',
    desc: 'User enters "Paid 1450 for groceries at DMart via UPI" or views monthly household analytics. Vite proxies /api/* to the API Gateway.',
    tech: 'React 18, TypeScript, Vite',
  },
  {
    id: 'gateway',
    title: '2. API Gateway (Port 8080)',
    role: 'Single Entry Point & Edge',
    desc: 'Spring Cloud Gateway attaches X-Correlation-Id, handles CORS, and routes /api/expenses/**, /api/budgets/**, /api/ai/**, /api/households/** using Eureka service discovery.',
    tech: 'Spring Cloud Gateway, Netty Reactive',
  },
  {
    id: 'eureka',
    title: '3. Eureka Registry (Port 8761)',
    role: 'Service Discovery',
    desc: 'Every microservice registers its host/port on startup. Gateway & OpenFeign resolve logical names like lb://ai-insight-service dynamically.',
    tech: 'Netflix Eureka Server',
  },
  {
    id: 'services',
    title: '4. Domain Microservices (8081–8083)',
    role: 'Bounded Contexts + DB-per-Service',
    desc: 'user-service (8081) owns Households & JWT; expense-service (8082) owns Expenses, Splits & Recurring Bills; budget-service (8083) owns Caps & Savings Goals. Each has its own PostgreSQL DB.',
    tech: 'Spring Boot 3.4, JPA, PostgreSQL 16+, Resilience4j',
  },
  {
    id: 'ai',
    title: '5. Local AI Engine (Port 8084)',
    role: 'NLP & Statistical Insights',
    desc: 'ai-insight-service parses natural language, auto-categorizes merchants with confidence scores, and computes month-end forecasts & budget alerts—100% locally with zero external API keys.',
    tech: 'Strategy Pattern, Regex NLP, Statistical Run-Rate',
  },
];

export const ArchitectureView: React.FC = () => {
  const [active, setActive] = useState(FLOW_STEPS[0].id);
  const current = FLOW_STEPS.find((s) => s.id === active) || FLOW_STEPS[0];

  return (
    <div className="arch-container">
      <div className="card">
        <div className="card-header">
          <div>
            <h2>Beginner-to-Architect System Flow</h2>
            <p className="muted">Click any stage below to trace how a household expense travels through the microservices.</p>
          </div>
          <span className="badge badge-info">6 Spring Boot Services + React</span>
        </div>

        <div className="flow-strip">
          {FLOW_STEPS.map((step, idx) => (
            <React.Fragment key={step.id}>
              <button
                className={`flow-node ${active === step.id ? 'active' : ''}`}
                onClick={() => setActive(step.id)}
              >
                <span className="flow-role">{step.role}</span>
                <strong>{step.title}</strong>
              </button>
              {idx < FLOW_STEPS.length - 1 && <ArrowRight className="flow-arrow" size={18} />}
            </React.Fragment>
          ))}
        </div>

        <div className="flow-detail">
          <h3>{current.title}</h3>
          <p>{current.desc}</p>
          <div className="tech-pill">
            <Layers size={14} /> Stack: {current.tech}
          </div>
        </div>
      </div>

      <div className="grid-3">
        <div className="card">
          <div className="icon-row"><Server size={20} className="accent" /> <h3>Database-per-Service</h3></div>
          <p className="muted">
            <code>user-service</code> → <code>expense_user_db</code><br />
            <code>expense-service</code> → <code>expense_core_db</code><br />
            <code>budget-service</code> → <code>expense_budget_db</code><br />
            Zero shared tables! Services communicate only over REST/Feign.
          </p>
        </div>
        <div className="card">
          <div className="icon-row"><ShieldCheck size={20} className="accent" /> <h3>Resilience4j Circuit Breaker</h3></div>
          <p className="muted">
            When <code>expense-service</code> calls <code>ai-insight-service</code> via OpenFeign, a Circuit Breaker
            protects the write path: if AI is down, expenses still save with category <code>OTHER</code>.
          </p>
        </div>
        <div className="card">
          <div className="icon-row"><Cpu size={20} className="accent" /> <h3>Pluggable AI Strategy</h3></div>
          <p className="muted">
            <code>AiCategorizerStrategy</code> decouples business logic from the AI implementation. Today it runs
            deterministic local NLP &amp; weighted scoring; tomorrow you can swap in an LLM bean.
          </p>
        </div>
      </div>

      <div className="card">
        <div className="icon-row"><Database size={20} className="accent" /> <h3>Port Map Quick Reference</h3></div>
        <div className="port-grid">
          <div><strong>5173</strong> React Vite UI</div>
          <div><strong>8080</strong> API Gateway</div>
          <div><strong>8761</strong> Eureka Discovery</div>
          <div><strong>8081</strong> User &amp; Household</div>
          <div><strong>8082</strong> Expense &amp; Bills</div>
          <div><strong>8083</strong> Budget &amp; Goals</div>
          <div><strong>8084</strong> Local AI Insights</div>
          <div><strong>5432</strong> PostgreSQL</div>
        </div>
      </div>
    </div>
  );
};

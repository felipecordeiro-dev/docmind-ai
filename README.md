# DocMind AI

Assistente inteligente de documentos com **RAG (Retrieval-Augmented Generation)** construído com **Java (Spring Boot + Spring AI)**, **PostgreSQL (`pgvector`)**, **React + TypeScript** e **Docker**.

## Arquitetura

- **`/backend`**: API REST em Java 21 + Spring Boot + Spring AI (Google Gemini) + `pgvector` para ingestão de PDFs, geração de embeddings e respostas com citação de fontes.
- **`/frontend`**: Interface web em React + TypeScript + Vite + Tailwind CSS para upload de documentos e chat interativo.
- **`docker-compose.yml`**: Banco PostgreSQL 16 com extensão `pgvector` pronta para uso.

## Como rodar localmente

1. Copie `.env.example` para `.env` e adicione sua `GEMINI_API_KEY`:
   ```bash
   cp .env.example .env
   ```
2. Suba o banco de dados `pgvector`:
   ```bash
   docker compose up -d
   ```
3. *(Em construção)* Instruções do `/backend` e `/frontend` serão adicionadas nas próximas etapas.

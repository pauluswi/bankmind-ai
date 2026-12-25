import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface Citation {
  chunkId: string;
  documentId: string;
  documentName: string;
  documentVersion: string;
  pageNumber: number | null;
  sectionTitle: string;
  excerpt: string;
}

export interface ProviderMetadata {
  provider: string;
  model: string;
  embeddingProvider: string;
  embeddingDimensions: number;
  simulated: boolean;
}

export interface ChatMessage {
  messageId: string;
  role: 'USER' | 'ASSISTANT';
  content: string;
  createdAt: string;
  status: 'ANSWERED' | 'INSUFFICIENT_EVIDENCE' | null;
  citations: Citation[];
  provider: ProviderMetadata | null;
  inputTokens: number;
  outputTokens: number;
}

export interface ConversationSummary {
  conversationId: string;
  title: string;
  createdAt: string;
  updatedAt: string;
  messageCount: number;
}

export interface Conversation extends Omit<ConversationSummary, 'messageCount'> {
  messages: ChatMessage[];
}

export interface KnowledgeDocument {
  documentId: string;
  documentName: string;
  category: string;
  classification: string;
  owner: string;
  allowedRoles: string[];
  versions: DocumentVersion[];
}

export interface DocumentVersion {
  versionId: string;
  version: string;
  effectiveDate: string;
  expiryDate: string | null;
  status: string;
  processingStatus: string;
  chunkCount: number;
  contentType: string;
  createdAt: string;
}

export interface ChatResponse {
  conversationId: string;
  messageId: string;
  answer: string;
  status: 'ANSWERED' | 'INSUFFICIENT_EVIDENCE';
  citations: Citation[];
  provider: ProviderMetadata;
  inputTokens: number;
  outputTokens: number;
}

export type FeedbackCategory =
  | 'HELPFUL'
  | 'NOT_HELPFUL'
  | 'INCORRECT_INFORMATION'
  | 'MISSING_INFORMATION'
  | 'INCORRECT_CITATION';

@Injectable({ providedIn: 'root' })
export class ChatService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8081/api/v1';

  listConversations() {
    return this.http.get<ConversationSummary[]>(`${this.apiUrl}/conversations`, {
      headers: this.sessionHeaders()
    });
  }

  listSources() {
    return this.http.get<KnowledgeDocument[]>(`${this.apiUrl}/documents`, {
      headers: this.sessionHeaders()
    });
  }

  getConversation(conversationId: string) {
    return this.http.get<Conversation>(`${this.apiUrl}/conversations/${conversationId}`, {
      headers: this.sessionHeaders()
    });
  }

  createConversation() {
    return this.http.post<Conversation>(`${this.apiUrl}/conversations`, {}, {
      headers: this.sessionHeaders()
    });
  }

  sendMessage(question: string, conversationId: string | null) {
    return this.http.post<ChatResponse>(`${this.apiUrl}/chat`, { question, conversationId }, {
      headers: this.sessionHeaders()
    });
  }

  submitFeedback(conversationId: string, messageId: string, category: FeedbackCategory) {
    return this.http.post<void>(`${this.apiUrl}/feedback`, {
      conversationId,
      messageId,
      category
    }, {
      headers: this.sessionHeaders()
    });
  }

  deleteConversation(conversationId: string) {
    return this.http.delete<void>(`${this.apiUrl}/conversations/${conversationId}`, {
      headers: this.sessionHeaders()
    });
  }

  private sessionHeaders(): HttpHeaders {
    const sessionId = localStorage.getItem('bankmind-session');
    if (!sessionId) {
      throw new Error('A signed-in demo session is required.');
    }
    return new HttpHeaders({ 'X-Session-Id': sessionId });
  }
}

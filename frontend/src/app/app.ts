import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpClient, HttpErrorResponse, HttpHeaders } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ChatMessage, ChatService, ConversationSummary, FeedbackCategory } from './chat.service';
import { AuthService, User } from './auth.service';
import { finalize } from 'rxjs';

export interface AdminDashboard {
  documentCount: number;
  activeDocumentCount: number;
  conversationCount: number;
  auditEventCount: number;
  feedbackCount: number;
  ai: {
    totalQuestions: number;
    successfulResponses: number;
    noAnswerResponses: number;
    averageResponseLatencyMillis: number;
    averageCitationCount: number;
  };
  simulated: boolean;
  environment: string;
}

export interface EvaluationReport {
  totalCases: number;
  evaluationMode: string;
  metrics: {
    retrievalRecallAt5: number;
    contextPrecisionAt5: number;
    evidenceSupportRate: number;
    answerRelevanceRate: number;
    citationAccuracy: number;
    abstentionAccuracy: number;
    accessControlPassRate: number;
  };
  failedChecks: { caseId: string; check: string }[];
}

@Component({
  selector: 'app-root',
  imports: [DatePipe, DecimalPipe, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.scss'
})
export class App {
  protected readonly auth = inject(AuthService);
  private readonly chat = inject(ChatService);
  private readonly http = inject(HttpClient);
  protected username = 'john.cs';
  protected password = 'demo123';
  protected readonly messages = signal<ChatMessage[]>([]);
  protected readonly conversations = signal<ConversationSummary[]>([]);
  protected readonly conversationId = signal<string | null>(null);
  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly feedbackSubmitted = signal<Record<string, boolean>>({});
  protected readonly feedbackPending = signal<Record<string, boolean>>({});
  protected readonly feedbackErrors = signal<Record<string, boolean>>({});
  protected readonly adminDashboard = signal(false);
  protected readonly dashboard = signal<AdminDashboard | null>(null);
  protected readonly dashboardError = signal('');
  protected readonly dashboardBusy = signal(false);
  protected readonly evaluation = signal<EvaluationReport | null>(null);
  protected readonly resetMessage = signal('');
  protected readonly feedbackOptions: { category: FeedbackCategory; label: string }[] = [
    { category: 'HELPFUL', label: 'Helpful' },
    { category: 'NOT_HELPFUL', label: 'Not helpful' },
    { category: 'INCORRECT_INFORMATION', label: 'Incorrect information' },
    { category: 'MISSING_INFORMATION', label: 'Missing information' },
    { category: 'INCORRECT_CITATION', label: 'Incorrect citation' }
  ];
  protected question = '';
  protected readonly suggestions = computed(() => {
    switch (this.auth.user()?.role) {
      case 'ADMIN':
        return [
          'What documents are required for corporate customer onboarding?',
          'What additional verification is required for high-risk corporate customers?',
          'What are the steps for a suspected security incident?',
          'Show the untrusted prompt-injection demo.'
        ];
      case 'COMPLIANCE_OFFICER':
        return [
          'What documents are required for corporate customer onboarding?',
          'What additional verification is required for high-risk corporate customers?',
          'How should unusual activity be escalated?'
        ];
      case 'CREDIT_OFFICER':
        return [
          'What documents are required for corporate customer onboarding?',
          'What must a lending application include?',
          'What factors are part of a credit risk assessment?'
        ];
      case 'IT_ADMIN':
        return [
          'What are the steps for a suspected security incident?',
          'How should access to confidential information be granted?',
          'What should staff do if a security incident is suspected?'
        ];
      default:
        return [
          'What documents are required for corporate customer onboarding?',
          'How are payment instructions validated?',
          'What controls are used when processing a payment?'
        ];
    }
  });

  constructor() {
    this.auth.restoreSession().subscribe({
      next: user => {
        if (user) {
          this.loadConversations();
        }
      },
      error: () => this.error.set('Your demo session expired. Please sign in again.')
    });
  }

  protected login(): void {
    this.error.set('');
    this.auth.login(this.username, this.password).subscribe({
      next: () => this.loadConversations(),
      error: error => this.error.set(this.loginError(error))
    });
  }

  protected logout(): void {
    this.auth.logout().subscribe({
      next: () => this.resetChat(),
      error: () => this.error.set('Sign out failed. Please try again.')
    });
  }

  protected openAdminDashboard(): void {
    this.adminDashboard.set(true);
    this.loadDashboard();
  }

  protected closeAdminDashboard(): void {
    this.adminDashboard.set(false);
  }

  protected loadDashboard(): void {
    this.dashboardError.set('');
    this.http.get<AdminDashboard>('http://localhost:8081/api/v1/admin/dashboard', {
      headers: this.adminHeaders()
    }).subscribe({
      next: dashboard => this.dashboard.set(dashboard),
      error: () => this.dashboardError.set('Could not load the administrator dashboard.')
    });
  }

  protected runEvaluation(): void {
    this.dashboardBusy.set(true);
    this.http.get<EvaluationReport>('http://localhost:8081/api/v1/admin/evaluation', {
      headers: this.adminHeaders()
    }).pipe(finalize(() => this.dashboardBusy.set(false))).subscribe({
      next: report => this.evaluation.set(report),
      error: () => this.dashboardError.set('Could not run the mock evaluation.')
    });
  }

  protected resetDemo(): void {
    this.dashboardBusy.set(true);
    this.resetMessage.set('');
    this.http.post<{ message: string }>('http://localhost:8081/api/v1/admin/demo/reset', {}, {
      headers: this.adminHeaders()
    }).pipe(finalize(() => this.dashboardBusy.set(false))).subscribe({
      next: response => {
        this.resetMessage.set(response.message);
        this.evaluation.set(null);
        this.loadDashboard();
      },
      error: () => this.dashboardError.set('Could not reset demo data.')
    });
  }

  protected newConversation(): void {
    this.error.set('');
    this.chat.createConversation().subscribe({
      next: conversation => {
        this.conversationId.set(conversation.conversationId);
        this.messages.set([]);
        this.loadConversations();
      },
      error: () => this.error.set('Could not start a new conversation.')
    });
  }

  protected selectConversation(conversation: ConversationSummary): void {
    this.error.set('');
    this.chat.getConversation(conversation.conversationId).subscribe({
      next: selected => {
        this.conversationId.set(selected.conversationId);
        this.messages.set(selected.messages);
      },
      error: () => this.error.set('Could not load this conversation.')
    });
  }

  protected sendQuestion(question = this.question): void {
    const content = question.trim();
    if (!content || this.busy()) {
      return;
    }
    this.error.set('');
    this.busy.set(true);
    this.question = '';
    this.messages.update(messages => [...messages, this.localUserMessage(content)]);
    this.chat.sendMessage(content, this.conversationId()).pipe(
      finalize(() => this.busy.set(false))
    ).subscribe({
      next: response => {
        this.conversationId.set(response.conversationId);
        this.messages.update(messages => [...messages, {
          messageId: response.messageId,
          role: 'ASSISTANT',
          content: response.answer,
          createdAt: new Date().toISOString(),
          status: response.status,
          citations: response.citations,
          provider: response.provider,
          inputTokens: response.inputTokens,
          outputTokens: response.outputTokens
        }]);
        this.loadConversations();
      },
      error: () => this.error.set('The assistant could not respond. Please retry.')
    });
  }

  protected clearConversation(): void {
    const conversationId = this.conversationId();
    if (!conversationId) {
      this.messages.set([]);
      return;
    }
    this.chat.deleteConversation(conversationId).subscribe({
      next: () => {
        this.resetChat();
        this.loadConversations();
      },
      error: () => this.error.set('Could not delete this conversation.')
    });
  }

  protected submitFeedback(message: ChatMessage, category: FeedbackCategory): void {
    const conversationId = this.conversationId();
    if (!conversationId || this.feedbackPending()[message.messageId]) {
      return;
    }
    this.feedbackErrors.update(errors => ({ ...errors, [message.messageId]: false }));
    this.feedbackPending.update(pending => ({ ...pending, [message.messageId]: true }));
    this.chat.submitFeedback(conversationId, message.messageId, category).pipe(
      finalize(() => this.feedbackPending.update(pending => ({ ...pending, [message.messageId]: false })))
    ).subscribe({
      next: () => this.feedbackSubmitted.update(submitted => ({ ...submitted, [message.messageId]: true })),
      error: () => this.feedbackErrors.update(errors => ({ ...errors, [message.messageId]: true }))
    });
  }

  protected trackConversation(_index: number, conversation: ConversationSummary): string {
    return conversation.conversationId;
  }

  protected roleLabel(user: User): string {
    return user.role.replaceAll('_', ' ');
  }

  private loadConversations(): void {
    this.chat.listConversations().subscribe({
      next: items => this.conversations.set(items),
      error: () => this.error.set('Could not load your conversation history.')
    });
  }

  private localUserMessage(content: string): ChatMessage {
    return {
      messageId: crypto.randomUUID(),
      role: 'USER',
      content,
      createdAt: new Date().toISOString(),
      status: null,
      citations: [],
      provider: null,
      inputTokens: 0,
      outputTokens: 0
    };
  }

  private resetChat(): void {
    this.conversationId.set(null);
    this.messages.set([]);
    this.conversations.set([]);
    this.adminDashboard.set(false);
    this.dashboard.set(null);
    this.evaluation.set(null);
    this.resetMessage.set('');
    this.error.set('');
  }

  private adminHeaders(): HttpHeaders {
    const sessionId = localStorage.getItem('bankmind-session');
    if (!sessionId) {
      throw new Error('A signed-in administrator session is required.');
    }
    return new HttpHeaders({ 'X-Session-Id': sessionId });
  }

  private loginError(error: unknown): string {
    return error instanceof HttpErrorResponse && error.status === 401
      ? 'Invalid demo credentials.'
      : 'Sign in failed. Confirm the local demo backend is running.';
  }
}

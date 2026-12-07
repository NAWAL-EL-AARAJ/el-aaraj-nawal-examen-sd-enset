import { Component, ElementRef, inject, signal, viewChild } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ChatService } from '../../services/chat.service';
import { errorMessage } from '../../services/error-message';

interface ChatMessage {
  role: 'user' | 'assistant' | 'error';
  text: string;
}

@Component({
  selector: 'app-chat',
  imports: [FormsModule],
  templateUrl: './chat.html',
  styleUrl: './chat.css',
})
export class ChatPage {
  private chatService = inject(ChatService);
  private messagesBox = viewChild<ElementRef<HTMLElement>>('messagesBox');

  messages = signal<ChatMessage[]>([
    {
      role: 'assistant',
      text: 'Bonjour ! Je suis votre assistant bancaire. Posez-moi une question sur les bénéficiaires ou les virements.',
    },
  ]);
  pending = signal(false);
  query = '';

  readonly suggestions = [
    'Liste tous les bénéficiaires',
    'Quels sont les virements en attente ?',
    'Donne le montant total des virements',
  ];

  send(text: string = this.query): void {
    const question = text.trim();
    if (!question || this.pending()) return;

    this.messages.update((m) => [...m, { role: 'user', text: question }]);
    this.query = '';
    this.pending.set(true);
    this.scrollToBottom();

    this.chatService.ask(question).subscribe({
      next: (answer) => {
        this.messages.update((m) => [...m, { role: 'assistant', text: answer }]);
        this.pending.set(false);
        this.scrollToBottom();
      },
      error: (err) => {
        this.messages.update((m) => [...m, { role: 'error', text: errorMessage(err) }]);
        this.pending.set(false);
        this.scrollToBottom();
      },
    });
  }

  private scrollToBottom(): void {
    setTimeout(() => {
      const el = this.messagesBox()?.nativeElement;
      if (el) el.scrollTop = el.scrollHeight;
    });
  }
}

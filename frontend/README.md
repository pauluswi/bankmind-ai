# BankMind AI Frontend

The frontend is the visual demo journey for BankMind AI. It presents an employee chat experience
and an administrator view for the local, mock-first banking knowledge system.

## Start the demo

From the repository root:

```bash
./demo.sh
```

Open `http://localhost:4200`. The backend is available at `http://localhost:8081`.

For direct frontend development:

```bash
cd frontend
npm start
```

## UI journey

### 1. Choose a demo role

The first screen is the fictional employee sign-in. It shows quick-start credentials for the
customer-service employee and administrator. Other seeded demo users can also sign in by entering
their usernames from the [demo user list](../README.md#demo-users).

Use `john.cs / demo123` for the employee journey or `admin / demo123` for the administrator
journey.

![Employee sign-in](docs/screenshots/01-login.png)

**Story:** The audience starts by signing in as a sample user. The UI identifies the application as
a mock banking demo; guided scenarios later switch roles automatically when needed.

### 2. Enter the employee workspace

After sign-in, the employee sees conversation history, a new-conversation action, role-specific
suggested questions, and a banking knowledge chat composer.

![Employee welcome workspace](docs/screenshots/02-employee-welcome.png)

**Story:** The employee can begin from a predefined policy question or ask a free-form question.
The interface establishes that answers use document permissions and inspectable source citations.

The guided scenario cards below the suggested prompts can also switch to the required demo role
and launch a focused example: an authorized answer, a role-restricted question, an unsupported
question, or the administrator-only untrusted-text fixture.

### 3. Explore authorized knowledge sources

Select **Knowledge sources** in the top bar to see documents the current role may access. Select
a document to inspect its category, classification, owner, allowed roles, and version status.
Selecting **Explore** on a citation takes the user directly to that document in the same explorer.

The source list comes from the authenticated document API, so the interface does not reveal
documents outside the signed-in role's permissions.

![Authorized source explorer](docs/screenshots/02a-authorized-sources.png)

**Story:** The employee can see which policy versions are active and which roles are authorized,
without exposing documents that their current role cannot access.

### 4. Receive an authorized answer

Ask:

```text
What documents are required for corporate customer onboarding?
```

The answer is assembled from authorized, active evidence and includes a verified source card.
The card identifies the document, version, section, and source excerpt.

![Authorized answer with citation](docs/screenshots/03-authorized-answer.png)

**Story:** The user can inspect both the answer and the policy evidence behind it. The mock
provider labels returned source text as untrusted document data.

### 5. Observe role-aware abstention

As `john.cs`, ask:

```text
Explain credit risk assessment and repayment capacity procedures.
```

The customer-service role cannot retrieve credit-risk evidence, so the assistant explicitly says
it does not have sufficient authorized information instead of fabricating a policy.

![Insufficient-evidence response](docs/screenshots/04-role-abstention.png)

**Story:** Role controls occur before retrieval reaches the mock LLM. The model is not responsible
for deciding whether a document is accessible.

### 6. Open the administrator dashboard

Sign out, sign in as `admin`, and select **Admin dashboard**. The dashboard summarizes documents,
active documents, questions, conversations, audit events, and feedback.

![Administrator dashboard](docs/screenshots/05-admin-dashboard.png)

**Story:** The administrator has a local operations view of the mock demo. Counts are in-memory
demo observations rather than production observability.

### 7. Run the AI quality evaluation

From the administrator dashboard, select **Run 40-case mock evaluation**. The UI displays
retrieval recall, context precision, abstention, and access-control outcomes.

![Mock AI evaluation result](docs/screenshots/06-admin-evaluation.png)

**Story:** The evaluation is repeatable and deterministic. It demonstrates quality signals for the
mock RAG pipeline without implying real-model or human benchmarking.

### 8. Reset the demonstration

Select **Reset demo data** to restore seeded documents and clear conversations, feedback, metrics,
and prior demo audit history. The action runs immediately (there is no confirmation dialog) and
displays a success message when the reset completes.

![Demo reset success message](docs/screenshots/07-demo-reset.png)

**Story:** The presenter can return to a known starting state without Docker or external
infrastructure.

## UI behavior summary

- Role switching uses the mock sign-in or the one-click guided scenarios.
- Chat conversations are stored in memory.
- Answers show status, citations, provider metadata, and estimated token counts.
- Employees can rate assistant responses.
- Administrators can run evaluation and reset demo state.
- Provider, document, session, and metrics data is simulated or in-memory.

## Build and test

```bash
npm test -- --watch=false
npm run build
```

# UX contract

## Navigation

Public routes are landing, demo, receipt verification, terms, and privacy. Signed-in voters use `/dashboard`; administrators use `/admin`. Direct protected access preserves the existing authentication and role guards.

## Forms and feedback

Forms use inline error text and `noValidate`. Submit actions become disabled while request work is underway. Destructive voter and candidate actions use an inline confirmation panel. Election-state changes use the same confirmation pattern.

## Async data

Dashboard, voter/election lists, candidate views, results, and audit views show static skeleton rows while loading. Each view provides an error alert and plain empty state.

## Shared ownership

`src/styles/tokens.css` is the runtime token source described in `DESIGN.md`. `src/components/UI.jsx` owns shared buttons, fields, alerts, state tags, skeletons, headings, and footer. `src/components/ElectionPanels.jsx` owns ballot, receipt, and table results presentation.
 
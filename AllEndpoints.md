# MPVA Backend - API Endpoints List

This document lists all the REST API endpoints exposed by the Modular Monolith backend.

---

## 1. Authentication (`/api/v1/auth`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **POST** | `/api/v1/auth/register` | Register a standard platform user account | Public |
| **POST** | `/api/v1/auth/login` | Login and receive JWT Access/Refresh tokens | Public |
| **POST** | `/api/v1/auth/refresh` | Refresh access token using a valid refresh token | Public |
| **POST** | `/api/v1/auth/logout` | Logout (invalidates access and refresh tokens) | Protected |
| **GET** | `/api/v1/auth/verify-email` | Verify a user email via inbox verification token | Public |
| **POST** | `/api/v1/auth/forgot-password`| Request a password reset email | Public |
| **POST** | `/api/v1/auth/reset-password` | Reset password using a valid reset token | Public |

## 2. Buyers (`/api/v1/buyers`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **POST** | `/api/v1/buyers` | Register a new Buyer account with a budget | Public |
| **GET** | `/api/v1/buyers/{id}` | Get buyer profile details by user ID | Protected |
| **GET** | `/api/v1/buyers` | List all buyers registered on the platform | Protected |

## 3. Sellers (`/api/v1/sellers`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **POST** | `/api/v1/sellers` | Register a new Seller account | Public |
| **GET** | `/api/v1/sellers/{id}` | Get seller profile details by user ID | Protected |
| **GET** | `/api/v1/sellers` | List all sellers registered on the platform | Protected |

## 4. Users (`/api/v1/users`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **GET** | `/api/v1/users/me` | Fetch profile details of the current authenticated user | Protected |
| **PUT** | `/api/v1/users/me/profile` | Update the current authenticated user's profile | Protected |
| **GET** | `/api/v1/users/{id}` | Get user details by user ID (Admin only) | Protected |
| **GET** | `/api/v1/users` | Page and list all platform users (Admin only) | Protected |
| **POST** | `/api/v1/users/{id}/roles/{role}` | Assign a role to a user (Admin only) | Protected |
| **DELETE**| `/api/v1/users/{id}/roles/{role}` | Remove a role from a user (Admin only) | Protected |
| **POST** | `/api/v1/users/{id}/suspend` | Suspend a user account (Admin only) | Protected |
| **POST** | `/api/v1/users/{id}/reactivate`| Reactivate a suspended user account (Admin only) | Protected |
| **DELETE**| `/api/v1/users/{id}` | Soft-delete a user account (Admin only) | Protected |

## 5. Properties (`/api/v1/properties`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **POST** | `/api/v1/properties` | Create a new property listing | Protected |
| **GET** | `/api/v1/properties/{id}` | Get detailed information for a property listing | Protected |
| **GET** | `/api/v1/properties/my` | List all property listings created by the current user | Protected |
| **GET** | `/api/v1/properties/search` | Search and filter properties by status/type/state | Protected |
| **PUT** | `/api/v1/properties/{id}` | Update property listing details | Protected |
| **POST** | `/api/v1/properties/{id}/submit` | Submit a property listing for verification check | Protected |
| **POST** | `/api/v1/properties/{id}/documents`| Upload an ownership document (multipart/form-data) | Protected |
| **DELETE**| `/api/v1/properties/{id}/documents/{documentId}`| Delete an uploaded ownership document | Protected |
| **DELETE**| `/api/v1/properties/{id}` | Soft-delete a property listing | Protected |

## 6. Verifications (`/api/v1/verifications`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **POST** | `/api/v1/verifications` | Request property verification (Buyer flow) | Protected |
| **GET** | `/api/v1/verifications/reference/{reference}`| Fetch verification details by reference number | Protected |
| **GET** | `/api/v1/verifications/property/{propertyId}`| Get verifications for a specific property | Protected |
| **GET** | `/api/v1/verifications` | Page/filter verifications by status (Officer only) | Protected |
| **POST** | `/api/v1/verifications/{id}/assign`| Assign verification to an officer (Admin/Officer only)| Protected |
| **POST** | `/api/v1/verifications/{id}/survey/complete`| Complete site survey check (Inspector only) | Protected |
| **POST** | `/api/v1/verifications/{id}/legal/complete`| Complete legal review check (Lawyer only) | Protected |
| **POST** | `/api/v1/verifications/{id}/registry/complete`| Complete registry check (Registry Clerk only) | Protected |
| **POST** | `/api/v1/verifications/{id}/complete`| Approve and complete property verification | Protected |
| **POST** | `/api/v1/verifications/{id}/fail` | Reject and fail property verification | Protected |
| **POST** | `/api/v1/verifications/{id}/escalate`| Escalate verification request for SLA override | Protected |

## 7. Payments (`/api/v1/payments`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **POST** | `/api/v1/payments` | Initiate a listing/verification payment (escrow prep) | Protected |
| **GET** | `/api/v1/payments/{reference}` | Get payment status and details by reference | Protected |
| **GET** | `/api/v1/payments/history` | Get payment logs of the current user | Protected |
| **POST** | `/api/v1/payments/webhook` | Paystack/Gateway webhook callback endpoint | Public |
| **POST** | `/api/v1/payments/{id}/refund` | Refund a completed payment transaction (Admin only)| Protected |

## 8. Documents (`/api/v1/documents`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **POST** | `/api/v1/documents` | Upload and register a document | Protected |
| **GET** | `/api/v1/documents/{id}` | Get document metadata by document ID | Protected |
| **GET** | `/api/v1/documents/property/{propertyId}`| Get documents attached to a property | Protected |
| **GET** | `/api/v1/documents/verification/{verificationRequestId}`| Get documents attached to a verification request | Protected |
| **GET** | `/api/v1/documents/seller/{sellerId}`| Get documents attached to a seller | Protected |
| **POST** | `/api/v1/documents/{id}/verify`| Mark an uploaded document as verified (Officer only) | Protected |

## 9. Insurance Policies (`/api/v1/insurance/policies`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **POST** | `/api/v1/insurance/policies/quotes`| Generate an insurance quote for a verified property | Protected |
| **GET** | `/api/v1/insurance/policies/{id}` | Get insurance policy by ID | Protected |
| **GET** | `/api/v1/insurance/policies/number/{policyNumber}`| Get insurance policy by policy number | Protected |
| **GET** | `/api/v1/insurance/policies/my` | Get all policies for the current user | Protected |
| **POST** | `/api/v1/insurance/policies/{id}/activate`| Activate an insurance policy after premium payment | Protected |
| **POST** | `/api/v1/insurance/policies/{id}/cancel`| Cancel an insurance policy (Officer/Admin only) | Protected |

## 10. Insurance Claims (`/api/v1/insurance/claims`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **POST** | `/api/v1/insurance/claims` | Submit an insurance claim | Protected |
| **GET** | `/api/v1/insurance/claims/{id}` | Get claim details by claim ID | Protected |
| **GET** | `/api/v1/insurance/claims/my` | Get claims submitted by the current user | Protected |
| **POST** | `/api/v1/insurance/claims/{id}/review` | Start review on a submitted claim (Officer only) | Protected |
| **POST** | `/api/v1/insurance/claims/{id}/approve`| Approve a reviewed claim (Officer only) | Protected |
| **POST** | `/api/v1/insurance/claims/{id}/reject` | Reject a reviewed claim (Officer only) | Protected |
| **POST** | `/api/v1/insurance/claims/{id}/settle` | Process claim payment settlement (Admin only) | Protected |

## 11. Trust Scores (`/api/v1/trust-scores`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **POST** | `/api/v1/trust-scores/calculate` | Calculate a property's trust score | Protected |
| **GET** | `/api/v1/trust-scores/property/{propertyId}`| Get trust score detail by property ID | Protected |
| **GET** | `/api/v1/trust-scores/verification/{verificationId}`| Get trust score detail by verification request ID| Protected |

## 12. Site Surveys (`/api/v1/surveys`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **POST** | `/api/v1/surveys` | Schedule an inspector site survey | Protected |
| **GET** | `/api/v1/surveys/verification/{verificationId}`| Get survey checklist and details by verification ID| Protected |
| **POST** | `/api/v1/surveys/{id}/start` | Start physical site inspection (Inspector only) | Protected |
| **POST** | `/api/v1/surveys/{id}/complete` | Submit inspection findings and complete survey | Protected |

## 13. Government Registry Checks (`/api/v1/registry-checks`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **POST** | `/api/v1/registry-checks` | Create a government registry validation check | Protected |
| **GET** | `/api/v1/registry-checks/verification/{verificationId}`| Fetch registry check status by verification ID | Protected |
| **POST** | `/api/v1/registry-checks/{id}/start`| Start registry investigation | Protected |
| **POST** | `/api/v1/registry-checks/{id}/complete`| Complete check and submit findings | Protected |

## 14. Legal Reviews (`/api/v1/legal-reviews`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **POST** | `/api/v1/legal-reviews` | Schedule legal review for property documentation | Protected |
| **GET** | `/api/v1/legal-reviews/verification/{verificationId}`| Fetch legal review details by verification ID | Protected |
| **POST** | `/api/v1/legal-reviews/{id}/assign`| Assign legal review to a lawyer | Protected |
| **POST** | `/api/v1/legal-reviews/{id}/approve`| Approve property legal checks | Protected |
| **POST** | `/api/v1/legal-reviews/{id}/reject` | Reject property legal checks | Protected |

## 15. Reports & Certificates (`/api/v1/reports`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **POST** | `/api/v1/reports/verification/{propertyId}`| Compile and generate a verification PDF report | Protected |
| **POST** | `/api/v1/reports/trust-certificate/{propertyId}`| Generate property validation trust certificate PDF | Protected |
| **POST** | `/api/v1/reports/insurance-certificate/{policyId}`| Generate insurance coverage certificate PDF | Protected |
| **GET** | `/api/v1/reports/{reportId}` | Get report metadata by ID | Protected |
| **GET** | `/api/v1/reports/{reportId}/download`| Generate temporary signed download link for PDF | Protected |
| **GET** | `/api/v1/reports/verify/{entityId}`| Public verification endpoint for QR code scans | Public |

## 16. Administration (`/api/v1/admin`)
| Method | Endpoint | Description | Public / Protected |
|---|---|---|---|
| **GET** | `/api/v1/admin/dashboard/stats` | Get high-level platform stats metrics (Admin only)| Protected |
| **GET** | `/api/v1/admin/audit-logs` | Page and query security audit logs (Admin only) | Protected |
| **GET** | `/api/v1/admin/configs` | Retrieve all platform config settings (Admin only)| Protected |
| **PUT** | `/api/v1/admin/configs/{key}` | Update weight or config setting value (Admin only) | Protected |
| **POST** | `/api/v1/admin/configs/initialize`| Seed default platform parameters (Admin only) | Protected |

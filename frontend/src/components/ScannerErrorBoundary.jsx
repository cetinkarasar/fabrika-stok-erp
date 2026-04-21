import React from "react";

export default class ScannerErrorBoundary extends React.Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false, message: "" };
  }

  static getDerivedStateFromError(error) {
    return {
      hasError: true,
      message: error?.message || "Kamera modulu yuklenemedi.",
    };
  }

  componentDidCatch(error) {
    // Gerekirse log servisine gonderilebilir.
    console.error("ScannerErrorBoundary", error);
  }

  render() {
    if (!this.state.hasError) {
      return this.props.children;
    }

    return (
      <div className="modal-backdrop" role="presentation" onClick={this.props.onClose}>
        <div className="modal qr-scan-modal" role="dialog" aria-modal="true" onClick={(e) => e.stopPropagation()}>
          <div className="modal__head">
            <h2>Barkod Tara</h2>
            <button type="button" className="modal__close" onClick={this.props.onClose} aria-label="Kapat">
              ×
            </button>
          </div>
          <div className="qr-scan-modal__body">
            <div className="state state--error">{this.state.message}</div>
            <div className="modal__actions">
              <button type="button" className="btn btn--ghost" onClick={this.props.onClose}>
                Geri Don
              </button>
            </div>
          </div>
        </div>
      </div>
    );
  }
}

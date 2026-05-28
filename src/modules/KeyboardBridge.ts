import {NativeModules} from 'react-native';

const {IzharKeyboard} = NativeModules;

/**
 * Types text into the currently focused input field via the keyboard service.
 */
export async function commitText(text: string): Promise<void> {
  try {
    await IzharKeyboard.commitText(text);
  } catch (error) {
    console.error('[KeyboardBridge] commitText failed:', error);
    throw error;
  }
}

/**
 * Deletes the last character in the focused input field.
 */
export async function deleteBackward(): Promise<void> {
  try {
    await IzharKeyboard.deleteBackward();
  } catch (error) {
    console.error('[KeyboardBridge] deleteBackward failed:', error);
    throw error;
  }
}

/**
 * Sends a sticker image to the current chat.
 * Rejects with a user-friendly message if the keyboard is not active.
 */
export async function sendSticker(filePath: string): Promise<void> {
  try {
    const active: boolean = await IzharKeyboard.isKeyboardActive();
    if (!active) {
      throw new Error(
        'Please switch to Izhar keyboard in your chat first.',
      );
    }
    await IzharKeyboard.sendSticker(filePath);
  } catch (error) {
    if (error instanceof Error) {
      throw error;
    }
    throw new Error('Failed to send sticker. Please try again.');
  }
}

/**
 * Returns true if the Izhar keyboard is currently the active IME.
 */
export async function isKeyboardActive(): Promise<boolean> {
  try {
    const result: boolean = await IzharKeyboard.isKeyboardActive();
    return result;
  } catch (error) {
    console.error('[KeyboardBridge] isKeyboardActive failed:', error);
    return false;
  }
}

/**
 * Opens Android's keyboard / input method settings screen.
 */
export async function openKeyboardSettings(): Promise<void> {
  try {
    await IzharKeyboard.openKeyboardSettings();
  } catch (error) {
    console.error('[KeyboardBridge] openKeyboardSettings failed:', error);
    throw error;
  }
}

const KeyboardBridge = {
  commitText,
  deleteBackward,
  sendSticker,
  isKeyboardActive,
  openKeyboardSettings,
};

export default KeyboardBridge;

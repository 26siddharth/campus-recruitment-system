/**
 * Login & Register - index.html only.
 * On success: store JWT in localStorage and redirect to role dashboard.
 */


(function () {
  // If already logged in, redirect to dashboard
  if (getToken() && getCurrentUser().role) {
    redirectToDashboard(getCurrentUser().role);
    return;
  }

  document.getElementById('showRegister').addEventListener('click', function (e) {
    e.preventDefault();
    document.getElementById('loginSection').classList.add('d-none');
    document.getElementById('registerSection').classList.remove('d-none');
  });

  document.getElementById('showLogin').addEventListener('click', function (e) {
    e.preventDefault();
    document.getElementById('registerSection').classList.add('d-none');
    document.getElementById('loginSection').classList.remove('d-none');
  });

  document.getElementById('regRole').addEventListener('change', function () {
    var role = document.getElementById('regRole').value;
    document.getElementById('studentFields').classList.toggle('d-none', role !== 'STUDENT');
    document.getElementById('companyFields').classList.toggle('d-none', role !== 'COMPANY');
  });

  document.getElementById('loginForm').addEventListener('submit', async function (e) {
    e.preventDefault();
    var errEl = document.getElementById('loginError');
    errEl.classList.add('d-none');
    try {
      var data = await api('/auth/login', {
        method: 'POST',
        body: JSON.stringify({
          email: document.getElementById('loginEmail').value,
          password: document.getElementById('loginPassword').value
        })
      });
      saveAuth(data);
      redirectToDashboard(data.role);
    } catch (err) {
      if (err.status === 403) {
        alert(err.message || 'Your account is pending admin approval.');
      }
      errEl.textContent = err.message || 'Login failed';
      errEl.classList.remove('d-none');
    }
  });

  document.getElementById('registerForm').addEventListener('submit', async function (e) {
    e.preventDefault();
    var errEl = document.getElementById('registerError');
    errEl.classList.add('d-none');
    var role = document.getElementById('regRole').value;
    var body = {
      name: document.getElementById('regName').value,
      email: document.getElementById('regEmail').value,
      password: document.getElementById('regPassword').value,
      role: role
    };
    if (role === 'STUDENT') {
      body.branch = document.getElementById('regBranch').value || null;
      body.cgpa = document.getElementById('regCgpa').value ? parseFloat(document.getElementById('regCgpa').value) : null;
      body.skills = document.getElementById('regSkills').value || null;
      body.backlogs = parseInt(document.getElementById('regBacklogs').value, 10) || 0;
    } else {
      body.companyName = document.getElementById('regCompanyName').value || body.name;
      body.website = document.getElementById('regWebsite').value || null;
      body.description = document.getElementById('regDescription').value || null;
    }
    try {
      var data = await api('/auth/register', {
        method: 'POST',
        body: JSON.stringify(body)
      });
      saveAuth(data);
      alert('Registration successful. ' + (data.approved ? '' : 'Your account is pending approval.'));
      redirectToDashboard(data.role);
    } catch (err) {
      errEl.textContent = err.message || 'Registration failed';
      errEl.classList.remove('d-none');
    }
  });
})();




/**
 * Login & Register - index.html only.
 */

/*
document.addEventListener("DOMContentLoaded", function () {

  const user = getCurrentUser();
  const token = getToken();

  // Redirect only if on index page AND logged in
  if (token && user.role && window.location.pathname.includes("index")) {
    redirectToDashboard(user.role);
  }

  const loginSection = document.getElementById('loginSection');
  const registerSection = document.getElementById('registerSection');

  const showRegisterBtn = document.getElementById('showRegister');
  const showLoginBtn = document.getElementById('showLogin');

  if (showRegisterBtn) {
    showRegisterBtn.addEventListener('click', function (e) {
      e.preventDefault();
      loginSection.classList.add('d-none');
      registerSection.classList.remove('d-none');
    });
  }

  if (showLoginBtn) {
    showLoginBtn.addEventListener('click', function (e) {
      e.preventDefault();
      registerSection.classList.add('d-none');
      loginSection.classList.remove('d-none');
    });
  }

  const roleSelect = document.getElementById('regRole');
  if (roleSelect) {
    roleSelect.addEventListener('change', function () {
      const role = roleSelect.value;
      document.getElementById('studentFields')
        .classList.toggle('d-none', role !== 'STUDENT');
      document.getElementById('companyFields')
        .classList.toggle('d-none', role !== 'COMPANY');
    });
  }

});
*/

/*-------------------
document.addEventListener("DOMContentLoaded", function () {

  console.log("app.js loaded");

  const loginSection = document.getElementById('loginSection');
  const registerSection = document.getElementById('registerSection');

  const showRegisterBtn = document.getElementById('showRegister');
  const showLoginBtn = document.getElementById('showLogin');

  if (showRegisterBtn) {
    showRegisterBtn.addEventListener('click', function (e) {
      e.preventDefault();
      console.log("Register clicked");
      loginSection.classList.add('d-none');
      registerSection.classList.remove('d-none');
    });
  }

  if (showLoginBtn) {
    showLoginBtn.addEventListener('click', function (e) {
      e.preventDefault();
      console.log("Login clicked");
      registerSection.classList.add('d-none');
      loginSection.classList.remove('d-none');
    });
  }

});

*/
/*

document.addEventListener("DOMContentLoaded", function () {

  console.log("app.js loaded");

  const loginSection = document.getElementById('loginSection');
  const registerSection = document.getElementById('registerSection');

  const showRegisterBtn = document.getElementById('showRegister');
  const showLoginBtn = document.getElementById('showLogin');

  if (showRegisterBtn) {
    showRegisterBtn.addEventListener('click', function (e) {
      e.preventDefault();
      console.log("Register clicked");
      loginSection.classList.add('d-none');
      registerSection.classList.remove('d-none');
    });
  }

  if (showLoginBtn) {
    showLoginBtn.addEventListener('click', function (e) {
      e.preventDefault();
      console.log("Login clicked");
      registerSection.classList.add('d-none');
      loginSection.classList.remove('d-none');
    });
  }

});
*/